package backend.academy.linktracker.scrapper.configurations;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.Protocol;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {
//    @Value("${spring.data.redis.cluster.nodes}")
//    private String nodes;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
            .setAddress("redis://127.0.0.1:6379");

        return Redisson.create(config);
//        String[] nodesArray = nodes.split(",");
//        if (nodesArray.length > 1) {
//            var clusterConfig = config.useClusterServers();
//            clusterConfig.setCheckSlotsCoverage(false);
//            clusterConfig.setRetryAttempts(15);
//            clusterConfig.setRetryInterval(2000);
//            clusterConfig.setTimeout(5000);
//            clusterConfig.setConnectTimeout(10000);
//            config.setProtocol(Protocol.RESP2);
//            for (String node : nodesArray) {
//                clusterConfig.addNodeAddress("redis://" + node.trim());
//            }
//        } else {
//            config.useSingleServer().setAddress("redis://" + nodesArray[0].trim());
//        }
//        return Redisson.create(config);
    }

}
