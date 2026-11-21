using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Utils.Animation;

[Cpp2IlInjected.Token(Token = "0x20003B8")]
[RequireComponent(typeof(TextMesh))]
public class SetFontColor : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001518")]
	public Vector4 color;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001519")]
	private TextMesh textMesh;

	[Cpp2IlInjected.Token(Token = "0x60013FE")]
	[Cpp2IlInjected.Address(RVA = "0x48FF40", Offset = "0x48EF40", VA = "0x18048FF40")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60013FF")]
	[Cpp2IlInjected.Address(RVA = "0x48FF80", Offset = "0x48EF80", VA = "0x18048FF80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001400")]
	[Cpp2IlInjected.Address(RVA = "0x490010", Offset = "0x48F010", VA = "0x180490010")]
	public SetFontColor()
	{
	}
}
