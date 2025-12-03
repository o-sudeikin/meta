package com.telxira.smsportal.meta.core.util;

import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;

public class FileUtil {

    public static Mono<ByteBuffer> convert(Mono<FilePart> filePartMono) {
        return filePartMono.flatMap(fp ->
                DataBufferUtils.join(fp.content())
                        .publishOn(Schedulers.boundedElastic())
                        .handle((dataBuffer, sink) -> {
                            ByteBuffer byteBuffer = ByteBuffer.allocate(dataBuffer.readableByteCount());
                            try {
                                Channels.newChannel(dataBuffer.asInputStream()).read(byteBuffer);
                            } catch (IOException e) {
                                sink.error(new RuntimeException(e));
                                return;
                            }
                            byteBuffer.flip();
                            DataBufferUtils.release(dataBuffer);
                            sink.next(byteBuffer);
                        })
        );
    }
}
