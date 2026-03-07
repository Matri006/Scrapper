package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.grpc.GetUpdatesRequest;
import backend.academy.linktracker.grpc.LinkUpdate;
import backend.academy.linktracker.grpc.SendUpdateRequest;
import backend.academy.linktracker.grpc.SendUpdateResponse;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import backend.academy.linktracker.grpc.LinkTrackerServiceGrpc.LinkTrackerServiceImplBase;

@Service
@Slf4j
public class GrpcService extends  LinkTrackerServiceImplBase {

    @Override
    public void getUpdates(GetUpdatesRequest request,
                           StreamObserver<LinkUpdate> responseObserver) {
        log.info("gRPC getUpdates для чата: {}", request.getChatId());

        //todo
        responseObserver.onCompleted();
    }

    @Override
    public void sendUpdate(SendUpdateRequest request, StreamObserver<SendUpdateResponse> responseObserver) {
        log.info("gRPC sendUpdate для чата: {}", request.getChatId());
        SendUpdateResponse response = SendUpdateResponse.newBuilder()
            .setSuccess(true)
            .setMessage("OK")
            .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
