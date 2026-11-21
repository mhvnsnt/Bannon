using Cpp2IlInjected;
using UnityEngine;

namespace GB.Networking.Utils;

[Cpp2IlInjected.Token(Token = "0x2000835")]
public class SyncDeltaThresholdOverride : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002956")]
	[SerializeField]
	public float DeltaThreshold;

	[Cpp2IlInjected.Token(Token = "0x6003245")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SyncDeltaThresholdOverride()
	{
	}
}
