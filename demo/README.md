### 总览

此项目为后端，目录结构如下：

```
demo/src/main/java/com/example/demo/
├── java/com/example/demo
│   ├── base                           // 基类
│   ├── configure                      // 配置类，接受yml配置文件参数
│   │   └── security                   // 权限认证相关
│   ├── controller                     // 前端请求接口
│   ├── dao                            // 数据库
│   ├── exception                      // 异常类型定义
│   ├── handler                        // 全局异常处理
│   ├── service                        // 服务类，逻辑功能实现
│   ├── utils                          // 工具类
│   └── vo                             // 实体类，对应程序内数据类型
└── resources
		├── application.yml                // 基础配置 (并指定开发/生产)
		├── application-dev.yml            // 开发环境配置
		├── application-prod.yml					 // 生产环境配置
		├── data.sql                       // 数据库初始化-初始化数据
		└── schema.sql                     // 数据库初始化-表结构声明
		
```



##### 请求调用流程

1. `configure.security.JwtFilter`过滤非授权访问（Spring框架调用）

2. `controller`请求入口 -> 调用`service`处理业务逻辑 -> 调用`dao`操作数据库

   (debug只要在controller处打断点就可以看清楚业务逻辑了)

##### 接口返回数据

参考`vo.response.Response`，为包含`code`和`data`字段的Json字符串

当程序抛出异常时，会被全局异常处理器`handler.GlobalHandler`捕获，并将`data`字段填充为报错信息



### 配置文件

+ 后端监听端口号：`application.yml`文件下`server.port`

+ 前端地址:`application-dev.yml`文件下`application.frontend`

+ 数据库：`application-dev.yml`文件下`spring.datasource`



### Service

为主要业务逻辑处理层，调用`dao`层提供的数据库接口实现业务逻辑

#### HostService

实现类为`service.impl.HostServiceImpl`，仍需要实现如下接口：

+ `public Application execApprove(Application application);`

  根据输入的申请（包含申请账户名、密码、端口号等）在对应主机上执行分配，根据对外分配的端口号填写Application对应字段并返回

+ `public void execRevoke(Application application);`

  在服务器上执行撤销申请对应的操作

+ `public boolean ifHostAccountExist(String ip, String hostAccountName);`

  判断服务器`ip`是否已经存在`hostAccountName`账户

为方便实现，`HostServiceImpl`已经提供了如下函数，用于ssh连接并执行命令：

``` java
/* 逐条语句执行，需保存Session */
// 连接到ip
private Session connect(String ip); 
// 执行命令，并返回String类型结果
private String exec(Session session, String command); 
// 关闭连接
private void close(Session session);

/* 一次性执行全部命令，不保存Session */
// commands内的指令按顺序执行，并按顺序返回List<String>的执行结果
private List<String> exec(String ip, List<String> commands)；
```

#### Strategy

用于实现自动分配前的检查策略，为接口：

```java
public interface Strategy {
    /**
     * 检查申请是否合法
     * @param userAccountName   用户名
     * @param ip                申请的IP
     * @param hostAccountName   申请的主机账户名
     * @param hostPassword      申请的主机密码
     * @param portsInDocker     申请的docker内端口号
     * @throws UnprocessableException   无法自动处理时抛出此异常，其构建参数为返回给用户的错误信息
     * @throws RejectException  拒绝申请时抛出此异常，其构建参数为返回给用户的错误信息
     */
    void checkApply(...) throws UnprocessableException, RejectException;
}
```

新增策略时请参考`service.strategy.ApplicationNumStrategy`：

+ 预设参数，通过`@Value`读取yml文件内的配置
+ 通过`@Autowired`注入所需的`dao`层接口，查询所需的数据库信息
+ 继承自`Strategy`并在类前注释`@Component`，该策略会被自动识别并启用



#### 直接修改数据库

数据库表参考`resources`目录下的`schema.sql`，需要注意：

+ 表`t_user_account_name`的`user_password`为加密字段，为`BCrypt`单向加密
+ 表`t_host`的`admin_host_password`为加密字段，为`AES`加密，密钥在yml文件中配置

如需临时获取加密后的结果，可以临时重启在某个controller的接口加一个print，这样访问这个接口就会打印出来（还是别单独放一个接口了

``` java
class xxx{
	@Autowired
  EncryptionUtils encryptionUtils;
  public void test(String s){
    String out;
    out = encryptionUtils.irreversibleEncry(s); // BCrypt加密
    out = encryptionUtils.reversibleEncry(s); 	// AES加密
    out = encryptionUtils.decrypt(s); 					// AES解密
    System.out.println(out);
  }
}
```

此外，一些枚举类型以int存储在数据库中，参考`base.constant`：

+ 申请状态：APPLYING(0), APPROVED(1), REJECTED(2)
+ 账户权限：ADMIN(0), USER(1)





