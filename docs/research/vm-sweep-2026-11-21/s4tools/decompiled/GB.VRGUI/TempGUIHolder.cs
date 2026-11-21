using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.UI;

namespace GB.VRGUI;

[Cpp2IlInjected.Token(Token = "0x200059C")]
public class TempGUIHolder : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D1E")]
	[SerializeField]
	private Text[] ScoreBlobs;

	[Cpp2IlInjected.Token(Token = "0x6002166")]
	[Cpp2IlInjected.Address(RVA = "0x5A11F0", Offset = "0x5A01F0", VA = "0x1805A11F0")]
	public void SetScore(int index, string score)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002167")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public TempGUIHolder()
	{
	}
}
