# Spring Boot MTLS Example


## Scripts
Run the following commands in the `certs` directory (i.e. src/main/resources/certs). 
Create the certs folder if this doesn't exist .

```bash
# Bash - Create a private CA

openssl genrsa -out ca.key 4096
openssl req -x509 -new -nodes -key ca.key -sha256 -days 3650 -subj "/CN=MyOrg-CA" -out ca.crt
```


```bash
# Bash - Create a server key/csr, then sign it with your CA

openssl genrsa -out server.key 4096
openssl req -new -key server.key -subj "/CN=your.server.hostname" -out server.csr

# Optional: add SANs
cat > server.ext <<EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage = digitalSignature, keyEncipherment
extendedKeyUsage = serverAuth
subjectAltName = @alt_names
[alt_names]
DNS.1 = your.server.hostname
EOF

openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial \
  -out server.crt -days 825 -sha256 -extfile server.ext
```

```bash
# Bash - Create a client key/csr and sign it (with clientAuth EKU)

openssl genrsa -out client.key 4096
openssl req -new -key client.key -subj "/CN=client-app-1" -out client.csr

cat > client.ext <<EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage = digitalSignature, keyEncipherment
extendedKeyUsage = clientAuth
EOF

openssl x509 -req -in client.csr -CA ca.crt -CAkey ca.key -CAcreateserial \
  -out client.crt -days 825 -sha256 -extfile client.ext

```


```bash
# Bash - Create server keystore and truststore (PKCS12)

# Server keystore with server keypair + cert chain
openssl pkcs12 -export -in server.crt -inkey server.key -certfile ca.crt \
  -name "server" -out server-keystore.p12 -passout pass:changeit

# Server truststore containing CA(s) that issue acceptable client certs
keytool -importcert -noprompt -alias my-ca -file ca.crt \
  -keystore server-truststore.p12 -storetype pkcs12 -storepass changeit
```


## Running the server

```bash
mvn spring-boot:run

# Or more completely
mvn clean compile spring:run
```

## Running the client


Using cUrl with the option -k for not validating the server certificate which is self-signed.
```bash
# Using curl
curl -k --cert ./client.crt --key ./client.key --cacert ./ca.crt https://localhost:8443/hello
```

Using HTTPie with the option --verify=no to not validate the server certificate which is self-signed.
```bash
# Using httpie
http --verify=no --cert=./client.crt --cert-key=./client.key https://localhost:8443/hello
```
