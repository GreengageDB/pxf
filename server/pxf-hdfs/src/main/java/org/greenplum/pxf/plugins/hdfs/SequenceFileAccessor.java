package org.greenplum.pxf.plugins.hdfs;

/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */


import lombok.Getter;
import org.apache.hadoop.fs.CreateFlag;
import org.apache.hadoop.fs.FileContext;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Options;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.SequenceFile;
import org.apache.hadoop.io.SequenceFile.CompressionType;
import org.apache.hadoop.io.Writable;
import org.apache.hadoop.io.compress.CompressionCodec;
import org.apache.hadoop.mapred.FileSplit;
import org.apache.hadoop.mapred.InputSplit;
import org.apache.hadoop.mapred.JobConf;
import org.apache.hadoop.mapred.SequenceFileInputFormat;
import org.apache.hadoop.mapred.SequenceFileRecordReader;
import org.greenplum.pxf.api.OneRow;
import org.greenplum.pxf.api.model.RequestContext;
import org.greenplum.pxf.plugins.hdfs.utilities.HdfsUtilities;

import java.io.IOException;
import java.util.EnumSet;

/**
 * A PXF Accessor for reading and writing Sequence File records
 */
public class SequenceFileAccessor extends HdfsSplittableDataAccessor {

    private FileContext fc;
    private Path file;
    @Getter
    private CompressionCodec codec;
    @Getter
    private CompressionType compressionType;
    private SequenceFile.Writer writer;
    private LongWritable defaultKey; // used when recordkey is not defined

    /**
     * Constructs a SequenceFileAccessor.
     */
    public SequenceFileAccessor() {
        super(new SequenceFileInputFormat<Writable, Writable>());
    }

    /**
     * Overrides virtual method to create specialized record reader
     */
    @Override
    protected Object getReader(JobConf jobConf, InputSplit split) throws IOException {
        return new SequenceFileRecordReader<>(jobConf, (FileSplit) split);
    }

    @Override
    public boolean openForWrite() throws Exception {
        LOG.debug("openForWrite");
        codec = getCompressionCodec(context);
        String filename = hcfsType.getUriForWrite(context, null, codec);

        // construct the output stream
        file = new Path(filename);
        FileSystem fs = file.getFileSystem(configuration);
        fc = FileContext.getFileContext(configuration);
        defaultKey = new LongWritable(context.getSegmentId());

        // We don't need neither to check file and folder neither create folder fos S3A protocol
        // We will check the file during the creation of the SequenceFile.Writer
        if (!HdfsUtilities.isS3Request(context)) {
            HdfsUtilities.validateFile(file, fs);
        }

        writer = null;
        return true;
    }

    /**
     * Compression: based on compression codec and compression type (default
     * value RECORD). If there is no codec, compression type is ignored, and
     * NONE is used.
     *
     * @param context - container where compression codec and type are held
     */
    private CompressionCodec getCompressionCodec(RequestContext context) {

        String userCompressCodec = context.getOption("COMPRESSION_CODEC");
        String userCompressType = context.getOption("COMPRESSION_TYPE");
        String parsedCompressType = parseCompressionType(userCompressType);

        compressionType = CompressionType.NONE;
        CompressionCodec codec = null;
        if (userCompressCodec != null) {
            codec = getCodec(userCompressCodec);

            try {
                compressionType = CompressionType.valueOf(parsedCompressType);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        String.format("Illegal value for compression type '%s'", parsedCompressType));
            }
            LOG.debug("Compression ON: compression codec: {}, compression type: {}",
                    userCompressCodec, compressionType);
        }
        return codec;
    }

    /*
     * Parses compression type for sequence file. If null, default to RECORD.
     * Allowed values: RECORD, BLOCK.
     */
    private String parseCompressionType(String compressType) {
        final String COMPRESSION_TYPE_RECORD = "RECORD";
        final String COMPRESSION_TYPE_BLOCK = "BLOCK";
        final String COMPRESSION_TYPE_NONE = "NONE";

        if (compressType == null) {
            return COMPRESSION_TYPE_RECORD;
        }

        if (compressType.equalsIgnoreCase(COMPRESSION_TYPE_NONE)) {
            throw new IllegalArgumentException(
                    "Illegal compression type 'NONE'. "
                            + "For disabling compression remove COMPRESSION_CODEC parameter.");
        }

        if (!compressType.equalsIgnoreCase(COMPRESSION_TYPE_RECORD)
                && !compressType.equalsIgnoreCase(COMPRESSION_TYPE_BLOCK)) {
            throw new IllegalArgumentException("Illegal compression type '"
                    + compressType + "'");
        }

        return compressType.toUpperCase();
    }

    @Override
    public boolean writeNextObject(OneRow onerow) throws IOException {
        Writable value = (Writable) onerow.getData();
        Writable key = (Writable) onerow.getKey();

        // init writer on first approach here, based on onerow.getData type
        // TODO: verify data is serializable.
        if (writer == null) {
            Class<? extends Writable> valueClass = value.getClass();
            Class<? extends Writable> keyClass = (key == null) ? LongWritable.class
                    : key.getClass();
            // create writer - do not allow overwriting existing file
            writer = SequenceFile.createWriter(fc, configuration, file, keyClass,
                    valueClass, compressionType, codec,
                    getWriterMetadata(), EnumSet.of(CreateFlag.CREATE),
                    Options.CreateOpts.createParent());
        }

        try {
            writer.append((key == null) ? defaultKey : key, value);
        } catch (IOException e) {
            LOG.error("Failed to write data to file: {}", e.getMessage());
            return false;
        }

        return true;
    }

    protected SequenceFile.Metadata getWriterMetadata() {
        return new SequenceFile.Metadata();
    }

    @Override
    public void closeForWrite() throws Exception {
        if (writer != null) {
            writer.sync();
            /*
             * From release 0.21.0 sync() is deprecated in favor of hflush(),
             * which only guarantees that new readers will see all data written
             * to that point, and hsync(), which makes a stronger guarantee that
             * the operating system has flushed the data to disk (like POSIX
             * fsync), although data may still be in the disk cache.
             */
            writer.hsync();
            writer.close();
        }
    }
}
