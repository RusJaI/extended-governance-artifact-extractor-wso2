This simulates the logic in WSO2 API Manager's governance component to extract the artifact type and definition from an API project zip file.

### To start in debug mode
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=5005 \
-jar extendedArtifactTypeExtractor-1.0-SNAPSHOT.jar apiProject_1763565075762.zip
