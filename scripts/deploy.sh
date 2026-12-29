sudo apt update
sudo apt install -y openjdk-21-jre-headless   # or openjdk-17-jre-headless
java -version


./mvnw clean package -DskipTests     # Maven -> target/myapp-0.0.1-SNAPSHOT.jar
# or
./gradlew bootJar    

scp -i LightsailDefaultKey-eu-west-2.pem target/myapp-0.0.1-SNAPSHOT.jar <user>@<INSTANCE_PUBLIC_IP>:/tmp/app.jar

# myapp = accident-book

sudo useradd -r -s /usr/sbin/nologin springapp
sudo mkdir -p /opt/myapp
sudo mv /tmp/app.jar /opt/myapp/app.jar
sudo chown -R springapp:springapp /opt/myapp


# Create /etc/systemd/system/myapp.service:
[Unit]
Description=My Spring Boot app
After=network.target

[Service]
User=springapp
EnvironmentFile=-/etc/myapp.env # the - in EnvironmentFile=-/etc/myapp.env makes a missing file non-fatal
ExecStart=/usr/bin/java -Xmx256m -jar /opt/myapp/app.jar --server.port=8080 --server.address=127.0.0.1
Restart=always
RestartSec=5
SuccessExitStatus=143

[Install]
WantedBy=multi-user.target
# Set -Xmx to roughly half of the instance's RAM
# ---end of file---


# Start and test the service:
sudo systemctl daemon-reload
sudo systemctl enable --now myapp
sudo systemctl status myapp
journalctl -u myapp -f          # live logs
curl http://127.0.0.1:8080/actuator/health   # or any endpoint you have


# Restart
sudo systemctl restart myapp

# logs if fails
sudo systemctl status myapp 
journalctl -u myapp -n 50 --no-pager