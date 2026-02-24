package org.zishu.friend;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"org.zishu.friend", "org.zishu.common"})
@MapperScan("org.zishu.**.mapper")
@EnableFeignClients(basePackages = "org.zishu.api")
public class OjFriendApplication {

    public static void main(String[] args) {
        SpringApplication.run(OjFriendApplication.class, args);
    }
}
