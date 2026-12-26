# 诛仙客户端连接端点调用链追踪（第71轮）

目标 APK：`laohu_Android_ZS_2_1198_0_202611111506_zx_4.7.37_30_signed.apk`  
Actions run：`51947101273`（成功）  
Artifact：`zhuxian-native-transport-analysis`，ID `17911567206`  
Artifact SHA-256：`d7294ef6badb518c58af6647f30766006639d9d448ff0b5c45106c901a427013`

## 本轮新增的调用链证据

1. `NetworkLogic.connect-update.asm` 中 `0x4c5a744` 是 NetworkLogic 的连接状态更新路径。其调用者包含 `0x46fa0e4`，该位置由上层 endpoint writer/callback 路径分支进入；因此已把“端点状态写入/交接”与 NetworkLogic 的连接状态机联系起来。
2. `0x4c5a744` 的代码保存传入的三个参数（`x0`、`w1`、`x2`），并在初始化完成后转交 `0x51e0a38`；后续连接状态逻辑还会调用 `0x4c5a930`。这表明它是连接状态/上下文交接的一部分，但目前反汇编仍不足以可靠地将各参数分别命名为 host、port、socket handle。
3. `Game.SocketAPI.Connect` 入口附近的连接实现包含连接状态、回调/上下文保存以及异步结果处理；调用者扫描在 `0x4958c84` 找到一处到 `0x552ce7c` 的直接调用。尚未通过完整上游数据流证明该调用点的参数就是服务器列表解析出来的地址和端口。
4. `EndpointDispatch.caller-0x41bf644.asm`、`EndpointDispatch.caller-0x41c0eb0.asm` 和 `EndpointDispatch.alternate-caller-0x449438c.asm` 展示了多个 callback/dispatch 分支。部分分支最终进入 `0x46f98e4`、`0x46f99b0` 或 `0x46f9f60` 等状态/回调处理函数；目前没有充分证据将它们全部归属到游戏主服连接流程。
5. `NetworkLogic.endpoint-state-writer.full-xrefs.txt` 表明 endpoint writer 附近有多处交叉引用，但大多数是通过函数指针、delegate 或共享状态对象进行间接调用。单靠直接 BL 扫描无法恢复完整的动态调用关系。

## 本轮结论

- 已确认客户端存在独立的 NetworkLogic 连接状态机、SocketAPI 连接实现，以及将 endpoint 状态交接给连接流程的代码路径。
- 还没有确认服务器列表的 host/port 字段如何逐一传入 SocketAPI.Connect；也没有确认某个打包公网地址是当前可用的主服。
- 不能据此宣布已找到可用私服地址，也不能宣称原版客户端已能连接本项目服务端。

## 下一步

优先反向追踪 `0x4958c84 -> 0x552ce7c` 的调用者与参数来源，并沿 `0x46fa0e4 -> 0x4c5a744 -> 0x51e0a38` 的参数寄存器/对象字段向上游追踪；随后对照 `LoginData.server-list-line-parsers.asm` 中的 IPv4、port 字段转换结果，确认是否存在同一对象/字段流入 connect 参数。若静态调用关系仍被 delegate/运行时反射遮断，则将该处标记为待动态验证，不推测地址或端口。

