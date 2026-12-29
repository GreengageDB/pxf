ARG JDK_IMAGE=eclipse-temurin:21-jdk-jammy
FROM $JDK_IMAGE

ARG HADOOP_VERSION=3.4.3 \
    HBASE_VERSION=2.6.5 \
    HIVE_VERSION=4.2.1 \
    TEZ_VERSION=0.10.5 \
    ZOOKEEPER_VERSION=3.9.5
# Versions
ENV HADOOP_VERSION=$HADOOP_VERSION \
    HBASE_VERSION=$HBASE_VERSION \
    HIVE_VERSION=$HIVE_VERSION \
    TEZ_VERSION=$TEZ_VERSION \
    ZOOKEEPER_VERSION=$ZOOKEEPER_VERSION

# URLs
ENV HADOOP_URL=https://archive.apache.org/dist/hadoop/core/hadoop-$HADOOP_VERSION/hadoop-$HADOOP_VERSION.tar.gz \
    HIVE_URL=https://archive.apache.org/dist/hive/hive-$HIVE_VERSION/apache-hive-$HIVE_VERSION-bin.tar.gz \
    HBASE_URL=https://archive.apache.org/dist/hbase/$HBASE_VERSION/hbase-$HBASE_VERSION-hadoop3-bin.tar.gz \
    TEZ_URL=https://archive.apache.org/dist/tez/$TEZ_VERSION/apache-tez-$TEZ_VERSION-bin.tar.gz \
    ZOOKEEPER_URL=https://archive.apache.org/dist/zookeeper/zookeeper-$ZOOKEEPER_VERSION/apache-zookeeper-$ZOOKEEPER_VERSION-bin.tar.gz

# HOMEs and CONFs
ENV HDFS_CONF_dfs_namenode_name_dir=file:///hadoop/dfs/name \
    HDFS_CONF_dfs_datanode_data_dir=file:///hadoop/dfs/data \
    HIVE_HOME=/opt/hive \
    TEZ_HOME=/opt/tez \
    ZOOKEEPER_HOME=/opt/zookeeper \
    HBASE_HOME_DIR=/opt/hbase \
    HADOOP_HOME=/opt/hadoop-$HADOOP_VERSION \
    HADOOP_CONF_DIR=/etc/hadoop

# System
ENV USER=root \
    MULTIHOMED_NETWORK=1 \
    PATH=$HADOOP_HOME/bin/:$HIVE_HOME/bin:$HBASE_HOME_DIR/bin/:$PATH

RUN apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
        net-tools curl wget netcat procps gnupg libsnappy-dev \
    && rm -rf /var/lib/apt/lists/*

# Download Hadoop
RUN set -x \
    && gz=/tmp/hadoop.tar.gz \
    && curl -fSL "$HADOOP_URL" -o "$gz" \
    && tar -xvf "$gz" -C /opt/ \
    && rm -f "$gz"

# Download Hive
RUN set -x \
    && gz=/tmp/hive.tar.gz \
    && curl -fSL "$HIVE_URL" -o "$gz" \
    && tar -xvf "$gz" -C /opt/ \
    && mv "/opt/apache-hive-${HIVE_VERSION}-bin" /opt/hive \
    && curl -fSL https://jdbc.postgresql.org/download/postgresql-9.4.1212.jar -o /opt/hive/lib/postgresql-jdbc.jar \
    && rm -f "$gz"

# Download HBase
RUN set -x \
    && gz=/tmp/hbase.tar.gz \
    && curl -fSL "$HBASE_URL" -o "$gz" \
    && tar -xvf "$gz" -C /opt/ \
    && mv "/opt/hbase-${HBASE_VERSION}-hadoop3" /opt/hbase \
    && rm -f "$gz"

# Download Tez
RUN set -x \
    && gz=/tmp/tez.tar.gz \
    && curl -fSL "$TEZ_URL" -o "$gz" \
    && tar -xvf "$gz" -C /opt/ \
    && mv "/opt/apache-tez-${TEZ_VERSION}-bin" /opt/tez \
    && rm -f "$gz"

# Download Zookeeper
RUN set -x \
    && gz=/tmp/zookeeper.tar.gz \
    && curl -fSL "$ZOOKEEPER_URL" -o "$gz" \
    && tar -xvf "$gz" -C /opt/ \
    && mv "/opt/apache-zookeeper-${ZOOKEEPER_VERSION}-bin" /opt/zookeeper \
    && rm -f "$gz"

# DIRs and SYMLINKs
RUN mkdir -p $HADOOP_HOME/logs \
             $HBASE_HOME_DIR/logs \
             /hadoop-data \
             /hadoop/dfs/name \
             /hadoop/dfs/data \
    && ln -s $HADOOP_HOME/etc/hadoop $HADOOP_CONF_DIR

# Configuration
COPY hive-site.xml $HIVE_HOME/conf/
COPY zoo.cfg $ZOOKEEPER_HOME/conf/
COPY tez-site.xml $TEZ_HOME/conf/
COPY healthcheck_hadoop.sh /
COPY start_hadoop.sh /

RUN chmod a+x /*.sh

ENTRYPOINT ["/start_hadoop.sh"]
