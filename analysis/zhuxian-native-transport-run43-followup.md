# 诛仙客户端原生传输分析：第 43 轮补充

目标 APK：`laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`

本轮工作流： [Analyze Zhuxian Native Game Transport](https://github.com/wan6sheng/688568/actions/runs/51914999149)

结果：GitHub Actions 的 native-transport job 全部步骤成功；分析产物 artifact ID 为 `17898877279`。

## 1. 登录服列表 URL getter

本轮新增反汇编：

- `LoginData.get-StrLoginDataUrl.asm`，RVA `0x476DDC8`
- `LoginData.get-LoginDataLocalLen.asm`，RVA `0x476DE50`

`get_StrLoginDataUrl` 的关键路径最终从 `LoginData` 单例实例读取偏移 `0xA0) 的字段；`get_LoginDataLocalLen` 从同一实例读取偏移 `0x98) 的字段。getter 本身没有 URL 字符串常量。因此目前只能确认 URL 是运行时对象状态，不能据此给出真实登录服列表地址。

`LoginDataUrl.string-object.hex` 当前提取到的是静态指针/元数据相关字节，不是可直接解码的 URL 字符串。不能将 SDK 域名或日志域名误报为游戏服列表 URL。

## 2. XOR 密钥初始化

本轮新增反汇编：

- `Game.XorCrypto.static-constructor.asm`，静态构造函数 RVA `0x552DAE8)
- `Game.XorCrypto.key-init.asm`，密钥初始化包装方法 RVA `0x552DA48)

静态构造函数通过 IL2CPP 字符串字面量加载路径取得一个字符串对象，将其写入 `s_Key`，并从该字符串对象的长度字段设置 `s_KeySize`。这确认了密钥来自客户端代码中的字符串字面量，而不是已知的 `MocapGlobalDefine.gXKGameKey` 字段。

本轮产物中的 `XorCrypto.key-string-object.hex` 和 `XorCrypto.key-source-pointer.hex` 尚未正确还原出该字面量文本；因此密钥的具体内容仍标记为**待验证**。不得把 `4dfc38d0ae8fd664` 或任一 SDK token 当成网络 XOR 密钥。

## 3. GC_LOGIN_RET 分发表

本轮提取到 `GC_LOGIN_RET.field-dispatch.txt`：

- 分发表共 56 个字段索引（0–55）。
- 字段 0–15 共用一个处理分支；字段 16–55 有独立或分组处理入口。
- 这张表只给出字段索引到反序列化处理器的映射，不能单独证明每个字段的业务名称和 protobuf 类型。
- 之前已由直接序列化/反序列化代码确认的前 15 个字段映射继续有效；其余字段仍需逐个关联处理器与 `dump.cs` 类字段。

## 4. 当前确认状态

| 项目 | 状态 |
|---|---|
| 4 字节长度 + 2 字节消息 ID 帧头 | 已确认 |
| 消息 ID 1–4 不走 XOR，其余消息走 XOR | 已确认 |
| XOR 为重复密钥字节异或 | 已确认 |
| XOR 密钥字面量内容 | 待验证 |
| CG_LOGIN 17 个字段 | 已确认 |
| GC_LOGIN_RET 前 15 个字段 | 已确认 |
| GC_LOGIN_RET 其余字段 | 部分映射，待验证 |
| 登录服列表 URL 的运行时读取字段 | 已定位 |
| 登录服列表 URL 的实际值 | 待验证 |

## 5. 下一步

1. 沿 `LoginData` 单例实例的创建/赋值路径追踪字段 `0xA0)，寻找运行时 URL 的配置来源。
2. 将 XOR 字符串字面量 token 与 IL2CPP metadata string-literal 表建立正确索引关系，再核对字符串对象长度和内容。
3. 按字段 16–55 的 handler 逐个关联 `GC_LOGIN_RET` 类字段，补齐角色列表与世界路由字段。
4. 在上述证据齐备前，不把未知值写入服务端默认配置，也不声称原版客户端已经兼容。

