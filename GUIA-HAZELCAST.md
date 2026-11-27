# Guía definitiva: integración de Hazelcast en tu proyecto Java

Vamos a rehacer la guía teniendo en cuenta toda la estructura que me has proporcionado, especialmente la jerarquía de herencia de tus mensajes.

Esta información cambia una decisión importante de la implementación anterior: no necesitamos crear una interfaz `MarketMessage`.

Tu diseño ya dispone de una clase padre común, `QuoteMessage`, que podemos aprovechar directamente para transportar todos los mensajes de cotización mediante Hazelcast.

Voy a explicar la integración desde cero, utilizando tus clases actuales y especificando qué debemos crear, qué debemos modificar y qué podemos dejar intacto.

# 1. Análisis de tu arquitectura actual

Antes de escribir código, vamos a entender cómo está construido tu sistema.

Actualmente tienes dos componentes principales:

- `MarketSimulator`: representa al cliente Simulator.
- `MarketMaker`: representa al cliente MarketMaker.

Ambos se comunican mediante `MessageChannel`, que utiliza dos colas locales.

## 1.1. Arquitectura actual de comunicación

```mermaid
flowchart TB
    subgraph SIM["SIMULATOR"]
        MS["MarketSimulator"]
    end

    subgraph CHANNEL["MESSAGE CHANNEL"]
        Q1[("LinkedBlockingQueue<br/>toMarketMaker")]
        Q2[("LinkedBlockingQueue<br/>toSimulator")]
    end

    subgraph MAKER["MARKET MAKER"]
        MM["MarketMaker"]
        SENDER["MarketMakerSender"]
    end

    MS -->|"QuoteRequest / QuoteStatusReport"| Q1
    Q1 --> MM
    MM --> SENDER
    SENDER -->|"QuoteMessage"| Q2
    Q2 --> MS
```

El funcionamiento actual es:

1. Simulator genera un `QuoteRequest`.
2. `MarketSimulator` lo introduce en `toMarketMaker`.
3. MarketMaker recupera la petición.
4. MarketMaker procesa la petición mediante `QuoteService`.
5. `MarketMakerSender` envía la respuesta.
6. La respuesta se introduce en `toSimulator`.
7. Simulator recupera la respuesta.

El problema es que ambas colas se crean utilizando:

```java
new LinkedBlockingQueue<>();
```

Estas colas existen únicamente en la memoria de la JVM donde se ejecuta la aplicación.

Si ejecutamos Simulator y MarketMaker en procesos independientes, cada aplicación tendrá sus propias colas y no podrán compartir mensajes.

Precisamente eso es lo que vamos a solucionar.

## 1.2. Análisis de tu jerarquía de mensajes

Esta es una de las partes más importantes de tu proyecto.

Tu estructura actual es:

```mermaid
classDiagram
    class QuoteMessage {
        <<abstract>>
        UUID requestId
        String instrumentIsin
    }

    class QuoteIdentifiedMessage {
        <<abstract>>
        UUID quoteId
    }

    class Quote {
        BigDecimal bidPrice
        BigDecimal askPrice
        Instant createdAt
        QuoteStatus status
    }

    class QuoteStatusReport {
        QuoteStatus status
    }

    class QuoteRequest
    class QuoteRequestReject
    class QuoteCancel

    QuoteMessage <|-- QuoteIdentifiedMessage
    QuoteMessage <|-- QuoteRequest
    QuoteMessage <|-- QuoteRequestReject
    QuoteIdentifiedMessage <|-- Quote
    QuoteIdentifiedMessage <|-- QuoteStatusReport
    QuoteIdentifiedMessage <|-- QuoteCancel
```

Lo importante es que todos los mensajes de cotización heredan de:

```java
public abstract class QuoteMessage
```

Esto nos permite utilizar directamente:

```java
IQueue<QuoteMessage>
```

Y transportar:

- `QuoteRequest`.
- `QuoteRequestReject`.
- `Quote`.
- `QuoteStatusReport`.
- `QuoteCancel`.
- Cualquier otro mensaje que herede de `QuoteMessage`.

Por tanto, descartamos la interfaz `MarketMessage` de la propuesta anterior.

## 1.3. ¿Qué ocurre con MarketData e Instrument?

Estos objetos no forman parte de la jerarquía `QuoteMessage`.

Si también quieres transportarlos mediante Hazelcast, tendremos que diseñar canales específicos para ellos o crear una jerarquía de mensajes de comunicación más general.

En esta primera implementación vamos a sustituir únicamente el mecanismo de comunicación de las cotizaciones.

# 2. Arquitectura que vamos a implementar

La arquitectura que recomiendo para comenzar es:

- MarketMaker será un miembro de Hazelcast.
- Simulator será un cliente Hazelcast.
- Hazelcast proporcionará las dos colas distribuidas.
- Mantendremos `MarketSimulator` y `MarketMakerSender` como abstracciones de comunicación.

```mermaid
flowchart TB
    subgraph SIM["JVM 1 - SIMULATOR"]
        S["Simulator"]
        MS["MarketSimulator"]
        MC1["MessageChannel"]
        CLIENT["Hazelcast Client"]
        S --> MS --> MC1 --> CLIENT
    end

    subgraph CLUSTER["HAZELCAST CLUSTER"]
        Q1[("IQueue<QuoteMessage><br/>toMarketMaker")]
        Q2[("IQueue<QuoteMessage><br/>toSimulator")]
    end

    subgraph MAKER["JVM 2 - MARKETMAKER"]
        MEMBER["Hazelcast Member"]
        MC2["MessageChannel"]
        LISTENER["MarketMakerMessageListener"]
        MM["MarketMaker"]
        SENDER["MarketMakerSender"]

        MEMBER --> MC2
        MC2 --> LISTENER
        LISTENER --> MM
        MM --> SENDER
    end

    CLIENT <--> Q1
    CLIENT <--> Q2
    MEMBER <--> Q1
    MEMBER <--> Q2
```

## 2.1. Responsabilidades de cada componente

| Componente | Responsabilidad |
|---|---|
| `MarketSimulator` | Enviar peticiones y recibir respuestas. |
| `MarketMaker` | Ejecutar la lógica de negocio. |
| `MarketMakerSender` | Enviar mensajes al Simulator. |
| `MessageChannel` | Proporcionar acceso a las colas Hazelcast. |
| `MarketMakerMessageListener` | Escuchar los mensajes entrantes. |
| `HazelcastClientConfig` | Configurar la conexión de Simulator. |
| `HazelcastMemberConfig` | Iniciar Hazelcast en MarketMaker. |
| Hazelcast | Transportar y almacenar temporalmente los mensajes. |

# 3. Incorporar las dependencias Maven

## 3.1. Dependencia de MarketMaker

```xml
<dependency>
    <groupId>com.hazelcast</groupId>
    <artifactId>hazelcast</artifactId>
    <version>${hazelcast.version}</version>
</dependency>
```

## 3.2. Dependencia de Simulator

```xml
<dependency>
    <groupId>com.hazelcast</groupId>
    <artifactId>hazelcast-client</artifactId>
    <version>${hazelcast.version}</version>
</dependency>
```

## 3.3. Centralizar la versión

```xml
<properties>
    <hazelcast.version>5.5.0</hazelcast.version>
</properties>
```

Nota: en la versión de Hazelcast 5.x que estamos utilizando, conviene comprobar la disponibilidad de los artefactos y las APIs según la versión concreta. Si empleamos el artefacto `hazelcast` en ambas aplicaciones, también podremos utilizar la API de cliente.

# 4. Preparar la serialización de QuoteMessage

Hazelcast tiene que transportar objetos entre dos procesos Java diferentes.

## 4.1. Modificar QuoteMessage

```java
package com.training.market.domain.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public abstract class QuoteMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final UUID requestId;
    protected final String instrumentIsin;

    protected QuoteMessage(UUID requestId, String instrumentIsin) {

        this.requestId = requestId;

        this.instrumentIsin =
                Objects.requireNonNull(instrumentIsin);
    }

    public UUID getRequestId() {
        return requestId;
    }

    public String getInstrumentIsin() {
        return instrumentIsin;
    }

    @Override
    public String toString() {

        return "\nQuoteMessage{" +
                "\nrequestId=" + requestId +
                "\n, instrumentIsin=" + instrumentIsin +
                "\n}";
    }
}
```

## 4.2. ¿Tenemos que modificar todas las clases Quote?

No es obligatorio volver a implementar `Serializable` en cada una.

Sin embargo, recomiendo añadir `serialVersionUID` en las clases serializables que intercambiaremos.

Por ejemplo:

```java
public class Quote extends QuoteIdentifiedMessage {

    private static final long serialVersionUID = 1L;

    // Resto de tu implementación
}
```

Y lo mismo para:

- `QuoteIdentifiedMessage`.
- `QuoteRequest`.
- `QuoteRequestReject`.
- `QuoteStatusReport`.
- `QuoteCancel`.

## 4.3. ¿Son serializables las propiedades que utilizas?

| Tipo | Serializable |
|---|---|
| `UUID` | Sí |
| `String` | Sí |
| `BigDecimal` | Sí |
| `Instant` | Sí |
| `QuoteStatus` | Sí, si es un enum |
| `boolean` | Sí |
| `Integer` | Sí |

Debemos revisar también cualquier otra propiedad que contengan las clases que todavía no me has proporcionado.

Importante: Java Serialization es una opción sencilla para comenzar, pero para producción podemos valorar Compact Serialization de Hazelcast.

# 5. Crear la configuración Hazelcast de MarketMaker

Crearemos el paquete:

```
com.training.market.config
```

Y dentro:

```
HazelcastMemberConfig.java
```

## 5.1. Implementación

```java
package com.training.market.config;

import com.hazelcast.config.Config;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("market-maker")
public class HazelcastMemberConfig {

    @Bean(destroyMethod = "shutdown")
    public HazelcastInstance hazelcastInstance() {

        Config config = new Config();

        config.setClusterName("market-cluster");

        config.setInstanceName("market-maker-instance");

        config.getNetworkConfig()
                .setPort(5701)
                .setPortAutoIncrement(false);

        config.getNetworkConfig()
                .getJoin()
                .getMulticastConfig()
                .setEnabled(false);

        return Hazelcast.newHazelcastInstance(config);
    }
}
```

## 5.2. Entender qué estamos configurando

### Nombre del clúster

```java
config.setClusterName("market-cluster");
```

### Nombre de instancia

```java
config.setInstanceName("market-maker-instance");
```

### Puerto

```java
config.getNetworkConfig()
        .setPort(5701)
        .setPortAutoIncrement(false);
```

### Desactivar multicast

```java
config.getNetworkConfig()
        .getJoin()
        .getMulticastConfig()
        .setEnabled(false);
```

### Crear la instancia

```java
Hazelcast.newHazelcastInstance(config);
```

Spring gestionará la instancia porque la hemos declarado como un Bean.

# 6. Crear la configuración Hazelcast de Simulator

Crearemos:

```
HazelcastClientConfig.java
```

Dentro del paquete:

```
com.training.market.config
```

## 6.1. Implementación

```java
package com.training.market.config;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("simulator")
public class HazelcastClientConfig {

    @Bean(destroyMethod = "shutdown")
    public HazelcastInstance hazelcastInstance() {

        ClientConfig config = new ClientConfig();

        config.setClusterName("market-cluster");

        config.getNetworkConfig()
                .addAddress("127.0.0.1:5701");

        return HazelcastClient.newHazelcastClient(config);
    }
}
```

## 6.2. Entender la configuración

### Nombre del clúster

```java
config.setClusterName("market-cluster");
```

Debe coincidir con el nombre configurado en MarketMaker.

### Dirección del miembro

```java
config.getNetworkConfig()
        .addAddress("127.0.0.1:5701");
```

Esta configuración sirve para ejecutar ambas aplicaciones en la misma máquina.

### Crear el cliente

```java
HazelcastClient.newHazelcastClient(config);
```

Esta llamada establece la conexión con el clúster.

# 7. Configurar los perfiles de Spring Boot

## 7.1. Configuración de MarketMaker

En su `application.properties`:

```properties
spring.profiles.active=market-maker
```

## 7.2. Configuración de Simulator

En su `application.properties`:

```properties
spring.profiles.active=simulator
```

Si ambas aplicaciones comparten un mismo proyecto Spring Boot, recomiendo activar los perfiles desde el comando de ejecución:

```bash
java -jar market-app.jar --spring.profiles.active=market-maker
```

Y:

```bash
java -jar market-app.jar --spring.profiles.active=simulator
```

# 8. Modificar MessageChannel

## 8.1. Nueva implementación

```java
package com.training.market.communication;

import com.hazelcast.collection.IQueue;
import com.hazelcast.core.HazelcastInstance;
import com.training.market.domain.model.quote.QuoteMessage;
import org.springframework.stereotype.Component;

@Component
public class MessageChannel {

    private final IQueue<QuoteMessage> toMarketMaker;

    private final IQueue<QuoteMessage> toSimulator;

    public MessageChannel(HazelcastInstance hazelcastInstance) {

        this.toMarketMaker =
                hazelcastInstance.getQueue("toMarketMaker");

        this.toSimulator =
                hazelcastInstance.getQueue("toSimulator");
    }

    public IQueue<QuoteMessage> getToMarketMaker() {
        return toMarketMaker;
    }

    public IQueue<QuoteMessage> getToSimulator() {
        return toSimulator;
    }
}
```

## 8.2. ¿Qué ha cambiado?

Antes:

```java
new LinkedBlockingQueue<>();
```

Ahora:

```java
hazelcastInstance.getQueue("toMarketMaker");
```

Esta llamada obtiene una referencia a la cola distribuida identificada por ese nombre.

### ¿Por qué utilizamos IQueue?

Porque `IQueue` es la abstracción de Hazelcast que representa una cola distribuida.

Podemos seguir utilizando:

- `offer()`
- `take()`
- `poll()`
- `put()`
- `peek()`

Con las particularidades propias de la implementación distribuida.

### Algo importante sobre los nombres

Ambas aplicaciones deben utilizar exactamente los mismos nombres:

```
toMarketMaker
toSimulator
```

Si Simulator y MarketMaker solicitan la cola con el mismo nombre, accederán a la misma estructura distribuida.

# 9. Modificar MarketSimulator

## 9.1. Nueva implementación

```java
package com.training.market.communication;

import com.training.market.domain.model.quote.QuoteMessage;
import com.training.market.domain.model.quote.QuoteRequest;
import com.training.market.domain.model.quote.QuoteStatusReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MarketSimulator {

    private static final Logger log =
            LoggerFactory.getLogger(MarketSimulator.class);

    private final MessageChannel channel;

    public MarketSimulator(MessageChannel channel) {
        this.channel = channel;
    }

    public void sendRequestQuote(QuoteRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "QuoteRequest cannot be null"
            );
        }

        boolean sent =
                channel.getToMarketMaker().offer(request);

        if (!sent) {
            throw new IllegalStateException(
                    "Unable to send QuoteRequest"
            );
        }
    }

    public QuoteMessage receiveResponse()
            throws InterruptedException {

        log.info("[RECEIVING RESPONSE]...");

        return channel.getToSimulator().take();
    }

    public void sendStatusReport(QuoteStatusReport report) {

        if (report == null) {
            throw new IllegalArgumentException(
                    "QuoteStatusReport cannot be null"
            );
        }

        boolean sent =
                channel.getToMarketMaker().offer(report);

        if (!sent) {
            throw new IllegalStateException(
                    "Unable to send QuoteStatusReport"
            );
        }
    }
}
```

## 9.2. ¿Por qué podemos mantener QuoteMessage como tipo de retorno?

Porque `QuoteMessage` es la clase padre de todos los mensajes de cotización.

Por ejemplo:

```java
QuoteMessage response =
        marketSimulator.receiveResponse();

if (response instanceof Quote quote) {

    // Procesar cotización

} else if (response instanceof QuoteRequestReject reject) {

    // Procesar rechazo

} else if (response instanceof QuoteCancel cancel) {

    // Procesar cancelación
}
```

# 10. Modificar MarketMakerSender

## 10.1. Nueva implementación

```java
package com.training.market.communication;

import com.training.market.domain.model.quote.QuoteMessage;
import org.springframework.stereotype.Component;

@Component
public class MarketMakerSender {

    private final MessageChannel channel;

    public MarketMakerSender(MessageChannel channel) {
        this.channel = channel;
    }

    public void send(QuoteMessage message) {

        if (message == null) {
            throw new IllegalArgumentException(
                    "Message cannot be null"
            );
        }

        boolean sent =
                channel.getToSimulator().offer(message);

        if (!sent) {
            throw new IllegalStateException(
                    "Unable to send message to Simulator"
            );
        }
    }
}
```

### ¿Por qué no cambiamos el tipo de parámetro?

Porque `QuoteMessage` ya es el padre común.

Podemos enviar cualquier objeto que herede de esa clase:

```java
sender.send(quote);
sender.send(quoteRequestReject);
sender.send(quoteCancel);
```

# 11. Crear MarketMakerMessageListener

MarketMaker necesita escuchar continuamente la cola `toMarketMaker`.

Esta clase será responsable de:

1. Recuperar los mensajes de Hazelcast.
2. Identificar el tipo de mensaje.
3. Invocar el método correspondiente de `MarketMaker`.

## 11.1. Crear la clase

Archivo:

```
communication/MarketMakerMessageListener.java
```

## 11.2. Implementación

```java
package com.training.market.communication;

import com.training.market.domain.model.quote.QuoteMessage;
import com.training.market.domain.model.quote.QuoteRequest;
import com.training.market.domain.model.quote.QuoteStatusReport;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class MarketMakerMessageListener {

    private static final Logger log =
            LoggerFactory.getLogger(
                    MarketMakerMessageListener.class
            );

    private final MessageChannel channel;

    private final MarketMaker marketMaker;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public MarketMakerMessageListener(
            MessageChannel channel,
            MarketMaker marketMaker
    ) {

        this.channel = channel;
        this.marketMaker = marketMaker;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {

        log.info("Starting MarketMaker message listener...");

        executor.submit(this::listen);
    }

    private void listen() {

        while (!Thread.currentThread().isInterrupted()) {

            try {

                QuoteMessage message =
                        channel.getToMarketMaker().take();

                log.info(
                        "[MESSAGE RECEIVED] {}",
                        message.getClass().getSimpleName()
                );

                processMessage(message);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                log.info("MarketMaker listener interrupted");

            } catch (Exception e) {

                log.error(
                        "Error processing incoming message",
                        e
                );
            }
        }
    }

    private void processMessage(QuoteMessage message) {

        if (message instanceof QuoteRequest request) {

            marketMaker.processRequest(request);

        } else if (message instanceof QuoteStatusReport report) {

            marketMaker.processStatusReport(report);

        } else {

            log.warn(
                    "Unsupported incoming message type: {}",
                    message.getClass().getSimpleName()
            );
        }
    }

    @PreDestroy
    public void shutdown() {

        log.info("Stopping MarketMaker message listener...");

        executor.shutdownNow();
    }
}
```

**Importante:** esta es una primera implementación funcional del consumidor. Para producción tendremos que contemplar reintentos, mensajes duplicados, idempotencia y recuperación ante errores. Además, `IQueue` no proporciona por sí sola garantías de entrega exactamente una vez.