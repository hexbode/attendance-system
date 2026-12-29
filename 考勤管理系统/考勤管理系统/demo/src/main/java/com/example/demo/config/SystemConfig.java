package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Configuration;

/**
 * 链访问相关配置，对应 application.properties 里的 system.* 前缀
 *
 * 由于碳链通链只对外暴露 WeBASE-Front，节点直连所需的 peers / 证书 / 私钥不再需要，
 * 签名由前置的本地私钥账户完成。
 */
@Data
@Configuration
@ConfigurationProperties(
    prefix = "system"
)
public class SystemConfig {

  /** WeBASE-Front 服务地址，如 http://10.51.3.149:5002 */
  private String frontUrl = "http://127.0.0.1:5002";

  /** 群组标识：FISCO BCOS 3.x 的 WeBASE-Front 使用 group0 这样的字符串 */
  private String groupId = "group0";

  /** 发起交易用的账户地址（须在 WeBASE-Front 的本地私钥库中） */
  private String userAddress;

  @NestedConfigurationProperty
  private ContractConfig contract;
}
