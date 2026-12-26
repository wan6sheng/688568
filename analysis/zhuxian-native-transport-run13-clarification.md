# Correction to native transport run 13 interpretation

This note narrows two statements in the run 13 report to what the disassembly actually proves.

## Send path (confirmed)

`ProtoPacket.SendPacket` calls helper `0x51b8cfc`. That helper builds a stream/buffer descriptor and calls `0x734803c`. At `0x734803c`, the code loads a function pointer from a table using an integer index and passes it into a larger dispatch/helper routine. The precise semantic identity of that callback (socket send, stream write, encryption, or another adapter) is not yet established.

## Receive path (confirmed, distinct)

`PacketDispatcher.ReceivePacket` calls its managed/native receive dispatch helper at `0x51c12c0`. The existence of this receive dispatch path is confirmed, but the current static artifacts do not prove it is the same callback table or same concrete transport implementation as the send path.

## Important correction

Do not describe send and receive as already proven to use the same transport callback. They are two separately observed paths that still need to be joined through callback registration/initialization and the concrete socket I/O implementation.

## Run 13 direct networking callsites

The artifact's `native-network-call-sites.txt` contains 13 direct BL callsites:

- `0x82a9d98` select
- `0x82e0d18` poll
- `0x82ec2f8` getaddrinfo
- `0x82ec9e4`, `0x82eca58`, `0x82ed368`, `0x82ee648` socket
- `0x82ecdb4` connect
- `0x82ecdf8` poll
- `0x82ed44c` recvfrom
- `0x82ed518` send
- `0x82ed60c` sendmsg
- `0x82ed72c` recvmsg

These are callsites in the native image; attribution to the actual game-session protocol remains pending.
