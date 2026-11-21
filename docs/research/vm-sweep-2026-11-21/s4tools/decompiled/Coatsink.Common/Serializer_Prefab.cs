using Cpp2IlInjected;
using UnityEngine;

namespace Coatsink.Common;

[Cpp2IlInjected.Token(Token = "0x2000497")]
public class Serializer_Prefab : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001809")]
	[ReadOnly]
	[SerializeField]
	private string _resourcePath;

	[Cpp2IlInjected.Token(Token = "0x17000218")]
	public string resourcePath
	{
		[Cpp2IlInjected.Token(Token = "0x6001997")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000219")]
	protected virtual bool requiresResourceFolder
	{
		[Cpp2IlInjected.Token(Token = "0x6001998")]
		[Cpp2IlInjected.Address(RVA = "0x3E26F0", Offset = "0x3E16F0", VA = "0x1803E26F0", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001999")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Serializer_Prefab()
	{
	}
}
