package shopapi.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import shopapi.authservice.grpc.AuthGrpcServiceGrpc;

@Configuration
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdown")
    public ManagedChannel authChannel(
            @Value("${auth.grpc.host}") String host,
            @Value("${auth.grpc.port}") int port) {

        return ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();
    }

    @Bean
    public AuthGrpcServiceGrpc.AuthGrpcServiceBlockingStub authStub(
            ManagedChannel authChannel) {

        return AuthGrpcServiceGrpc.newBlockingStub(authChannel);
    }
}