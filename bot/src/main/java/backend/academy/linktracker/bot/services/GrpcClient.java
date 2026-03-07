package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.grpc.LinkTrackerServiceGrpc;
import backend.academy.linktracker.grpc.LinkTrackerServiceGrpc.LinkTrackerServiceBlockingStub;
import backend.academy.linktracker.grpc.LinkUpdate;
import backend.academy.linktracker.grpc.SendUpdateRequest;
import backend.academy.linktracker.grpc.SendUpdateResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GrpcClient {

    private ManagedChannel channel;
    private LinkTrackerServiceBlockingStub blockingStub;


    @PostConstruct
    public void init(){
        channel = ManagedChannelBuilder.forAddress("localhost", 9090)
            .usePlaintext()
            .build();
        blockingStub = LinkTrackerServiceGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        if (channel != null) {
            channel.shutdown();
        }
    }

    public void sendUpdate(Long chatId, LinkUpdate update) {
        SendUpdateRequest request = SendUpdateRequest.newBuilder()
            .setChatId(chatId)
            .setUpdate(update)
            .build();

        SendUpdateResponse response = blockingStub.sendUpdate(request);
        log.info("Ответ: {}", response.getMessage());
    }
}
