#!/bin/bash
# GGDB_IMAGE is from https://github.com/GreengageDB/greengage/tree/main/ci
export GGDB_IMAGE=${GGDB_IMAGE:-greengagedb/ggdb6_ubuntu:6.32.0}
export IT_IMAGE=${IT_IMAGE:-greengagedb/ggdb6_pxf_automation}
export IT_TAG=${IT_TAG:-it}

export SCRIPT_DIR=${SCRIPT_DIR:-$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)}

echo "=============================="
echo "      Clean the project       "
echo "=============================="
pushd $SCRIPT_DIR/../../server
./gradlew clean
popd

# Uncomment this section if image is not available in the docker registry
#echo "===================================="
#echo "      Build Hadoop 3.4.3 image      "
#echo "===================================="
#pushd $SCRIPT_DIR/hadoop
#docker build -f Dockerfile -t greengagedb/pxf-hadoop:3.4.3 .
#popd

# #echo "===================================="
# #echo "      Build Vault image      "
# #echo "===================================="
# docker build -f $SCRIPT_DIR/vault/Dockerfile -t greengagedb/pxf-vault-test .

echo "=============================="
echo "Build PXF image for automation"
echo "=============================="
pushd $SCRIPT_DIR/../..
mkdir -p .cache
docker build --no-cache -t "$IT_IMAGE:$IT_TAG" --build-arg GGDB_IMAGE -f ci/Dockerfile.integration . ; exit_code=$?
popd
exit $exit_code
