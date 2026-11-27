package com.training.market.config;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("simulator")
public class HazelcastClientConfig {

    @Value("${hazelcast.client.cluster-name}")
    private String clusterName;

    @Value("${hazelcast.client.address}")
    private String address;

    @Bean(destroyMethod = "shutdown")
    public HazelcastInstance hazelcastInstance() {

        ClientConfig config = new ClientConfig();
        config.setClusterName(clusterName);
        config.getNetworkConfig().addAddress(address);

        return HazelcastClient.newHazelcastClient(config);
    }
}
