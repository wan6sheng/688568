# 诛仙 APK 网络封包、密钥初始化与服务器列表分析（第61轮）

目标 APK：`laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`

本轮 Actions run：`51940236619`  
Artifact：`zhuxian-native-transport-analysis`（ID `17909072928`）  
Artifact SHA-256：`3c1fbd4153c173ca12248e29d9ac4b01c4e78346a9126d6df4a18199c36af465`

## 已确认

1. APK 中有两个独立的服务器列表资源：`assets/ServerList.txt`（10,729 bytes）和 `assets/ServerList_Reset.txt`（2,740 bytes）。两者具有 `[serverlist]`、`[serverlistipv6]`、`[testlist]`、`[otherconfig]` 等节；列表行包含 serverId、worldId、名称、IPv4、端口和状态字段。主列表还含有本机条目 `127.0.0.1:3341`。这些是打包时的客户端配置/历史环境数据，不能据此判断公网地址今天仍在线，也不能当作本项目私服的地址。
2. `LoginData` 有服务器列表初始化、行解析、`StrLoginDataUrl` 和 `LoginDataLocalLen` 访问路径。资源的 `otherconfig` 节包含登录数据同步 URL 与本地长度配置；该 PHP URL 属于列表配置中的角色信息同步字段，不应误认为游戏 TCP 主服地址。
3. 发送路径（`NetworkLogic.send-input-crypto.asm`，约 RVA `0x4c59b10`）读取序列化 payload 长度，并为 `payload length + 6` 分配输出缓冲区。结合此前恢复的接收路径，可将“4 字节长度 + 2 字节消息 ID + payload”提升为有多处静态证据支持的帧结构判断。
4. 接收路径（`NetworkLogic.input-packet-crypto.asm`，约 RVA `0x4c5a0cc`）将输入数据交给解析 helper；调用点传入最大长度常量 `0x40000`（262,144）。该值是此处传入的处理上限，不等同于实际每个网络包的长度。
5. `Game.XorCrypto` 的逐字节循环从数据和密钥缓冲区取字节，执行 XOR（ARM64 指令 `eor`），再写回数据。密钥读取以索引取模循环访问密钥字节，确认这是循环密钥 XOR 处理。密钥的真实内容、完整初始化来源和运行时值仍未恢复。
6. 密钥设置入口的静态字段/metadata accessor 路径已定位（约 RVA `0x552da48`，访问器 token `0xb756`），但当前反汇编显示的是属性/字段访问和赋值分派，未揭示实际密钥字节常量。因此不能宣称密钥已破解或已可生成兼容数据包。

## 仍待验证

- 4 字节帧长度字段与 2 字节消息 ID 的具体字节序、长度字段是否包含自身/消息 ID，以及消息 ID 在发送端的实际写入点。
- XOR 密钥的真实字节、初始化调用者及是否会随会话/服务器变化。
- 服务器列表的下载/覆盖更新流程、当前可用的正式环境与测试环境配置。
- 从登录 HTTP/SDK 流程到游戏 TCP 连接的完整服务端地址传递链。
- 服务端握手、认证令牌校验、压缩/加密顺序和各消息的 protobuf wire 字段。

## 对服务端实现的影响

可先按可配置的帧 codec 设计：4-byte length、2-byte message ID、payload；把长度字节序、长度语义和 XOR key 做成明确的待配置项，不写死猜测值。服务器列表可用项目自有的测试配置（例如 localhost 或自有服务器地址），不可复用 APK 中历史第三方地址。下一步优先追踪：发送端 6-byte 头部写入函数、长度字段的 byte-order helper、XOR key setter 的调用者，以及服务器列表是否通过远程 URL 更新。

本报告只记录静态分析证据；尚未实现原版客户端兼容登录，也未证明任何历史公网服务器当前可用。
