package fr.cgi.learninghub.flashquizz.model;

import jakarta.ws.rs.core.StreamingOutput;

public class RangeFileData {
    public final StreamingOutput stream;
    public final long fileLength;
    public final long start;
    public final long end;
    public final long contentLength;

    public RangeFileData(StreamingOutput stream, long fileLength, long start, long end, long contentLength) {
        this.stream = stream;
        this.fileLength = fileLength;
        this.start = start;
        this.end = end;
        this.contentLength = contentLength;
    }
}