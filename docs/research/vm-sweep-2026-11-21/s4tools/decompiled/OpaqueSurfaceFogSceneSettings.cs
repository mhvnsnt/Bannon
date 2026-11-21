using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001AD")]
[ExecuteInEditMode]
public class OpaqueSurfaceFogSceneSettings : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40006E4")]
	public OpaqueSurfaceFogRendererFeature rendererFeature;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40006E5")]
	public OpaqueSurfaceFogRendererFeature.OpaqueSurfaceFogSettings settings;

	[Cpp2IlInjected.Token(Token = "0x60008D7")]
	[Cpp2IlInjected.Address(RVA = "0x73E050", Offset = "0x73D050", VA = "0x18073E050")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008D8")]
	[Cpp2IlInjected.Address(RVA = "0x73E050", Offset = "0x73D050", VA = "0x18073E050")]
	private void UpdateSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60008D9")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public OpaqueSurfaceFogSceneSettings()
	{
	}
}
