package com.yu.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileInfo implements Comparable<FileInfo>, Serializable {
    private String fileName;
    private long timestamp;
    private String time;
    private long size;

    @Override
    public int compareTo(FileInfo o) {
        int result = Long.compare(o.getTimestamp(), timestamp);
        if (result == 0) {
            return fileName.compareTo(o.getFileName());
        }
        return result;
    }
}
