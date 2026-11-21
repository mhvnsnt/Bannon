using System;
using Coatsink.Common;
using Cpp2IlInjected;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000085")]
public class JK3DAtlasMaterials : ConstArray<JK3DAtlasMaterial>
{
	[Cpp2IlInjected.Token(Token = "0x6000276")]
	[Cpp2IlInjected.Address(RVA = "0x3DFD20", Offset = "0x3DED20", VA = "0x1803DFD20")]
	public JK3DAtlasMaterials(uint size)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000277")]
	[Cpp2IlInjected.Address(RVA = "0x3DFD90", Offset = "0x3DED90", VA = "0x1803DFD90")]
	private JK3DAtlasMaterials()
	{
	}
}
