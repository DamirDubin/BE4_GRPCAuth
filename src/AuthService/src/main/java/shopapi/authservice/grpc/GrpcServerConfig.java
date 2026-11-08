package shopapi.authservice.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.CommandLineRunner;
import io.grpc.protobuf.services.ProtoReflectionService;

@Configuration
public class GrpcServerConfig {

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server grpcServer(AuthGrpcService authGrpcService) {

        Server server = ServerBuilder
                .forPort(9090)
                .addService(authGrpcService)
                .addService(ProtoReflectionService.newInstance())
                .build();

        return server;
    }

    @Bean
    public CommandLineRunner grpcServerRunner(Server server) {
        return args -> server.awaitTermination();
    }
}