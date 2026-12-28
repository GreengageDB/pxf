### How to run integration tests

Integration tests start from the docker container with a service name `mdw`

## Run all integration tests

```shell
bash run_it.sh true
```
The script builds images, starts the test environment and runs integration tests.

## Run specific integration tests 

Build images:
```shell
bash build-images.sh
```
Start test environment:
```shell
docker compose up -d
```
Wait until all containers started and their status is healthy.

If you edit the tests after startup, run `PROJECT=env bash sync_it.sh` to
update the files without rebuilding the image. This assumes the default
Compose project name for this directory (`env`); use the actual project name
if it differs. The sync does not run any tests. Run one of the commands below
after it completes. See [the local workflow](README.md#rerun-updated-tests-on-running-environment)
for details and SSL usage.

It is possible to run a specific test, all tests from a specific class or group.

Start all tests from the specific class:
```shell
docker compose exec mdw sudo -H -u gpadmin bash -l -c 'pushd $TEST_HOME && make TEST=JdbcHiveTest'
```

Start a specific test:
```shell
docker compose exec mdw sudo -H -u gpadmin bash -l -c 'pushd $TEST_HOME && make TEST=JdbcHiveTest#jdbcHiveRead'
```

Start all tests from the specific group:
```shell
docker compose exec mdw sudo -H -u gpadmin bash -l -c 'pushd $TEST_HOME && make GROUP=gpdb'
```

By default, external table is used in all tests. In order to use foreign table feature, additional parameter USE_FDW should be passed.\
In this case only tests marked with annotation @WorksWithFDW are be executed. Others are skipped.
```shell
docker compose exec mdw sudo -H -u gpadmin bash -l -c 'pushd $TEST_HOME && make GROUP=gpdb USE_FDW=true'
```

### How to build Hadoop image for integration tests
```shell
cd pxf/automation/env/hadoop/
docker build -f Dockerfile -t greengagedb/pxf-hadoop:3.4.3 .
```
The Dockerfile defaults to the Hadoop 3.4.3 component stack
(Hive 4.2.1, HBase 2.6.5, Tez 0.10.5, ZooKeeper 3.9.5, JDK 21).

In order to build another version, specify corresponding component versions inline or pass them via --build-arg 

### Run PXF with SSL
```shell
docker compose -f docker-compose-ssl.yaml up -d
```