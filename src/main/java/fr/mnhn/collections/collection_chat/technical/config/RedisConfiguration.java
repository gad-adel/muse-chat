package fr.mnhn.collections.collection_chat.technical.config;

import io.lettuce.core.ReadFrom;
import io.lettuce.core.RedisURI;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
@Configuration
@Slf4j
public class RedisConfiguration {

    private final RedisProperties redisProperties;

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        if (redisProperties.getSentinel() != null && StringUtils.hasLength(redisProperties.getSentinel().getMaster())) {
            StringBuilder uriBuilder = new StringBuilder();
            uriBuilder.append("redis-sentinel://");
            uriBuilder.append(redisProperties.getPassword());
            uriBuilder.append("@");
            uriBuilder.append(String.join(",", redisProperties.getSentinel().getNodes()));
            uriBuilder.append("/");
            uriBuilder.append(redisProperties.getDatabase());
            uriBuilder.append("?sentinelMasterId=");
            uriBuilder.append(redisProperties.getSentinel().getMaster());

            RedisURI redisUri = RedisURI.create(uriBuilder.toString());
            // this foreach fixes my code
            redisUri.getSentinels().forEach(redisSentinelUri ->
                    redisSentinelUri.applyAuthentication(redisUri)
            );
            return new LettuceConnectionFactory(
                    LettuceConnectionFactory.createRedisConfiguration(redisUri),
                    LettuceClientConfiguration.builder()
                            .readFrom(ReadFrom.REPLICA_PREFERRED)
                            .build()
            );
        }
        // else standalone
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisProperties.getHost());
        config.setPort(redisProperties.getPort());
        config.setPassword(redisProperties.getPassword());
        config.setUsername(redisProperties.getUsername());
        config.setDatabase(redisProperties.getDatabase());

        return new LettuceConnectionFactory(config);
    }

    @Bean
    public RedisTemplate<?, ?> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<?, ?> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        return template;
    }
}
