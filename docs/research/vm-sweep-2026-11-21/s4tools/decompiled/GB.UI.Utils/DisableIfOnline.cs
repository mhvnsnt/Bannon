using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils;

[Cpp2IlInjected.Token(Token = "0x2000736")]
public class DisableIfOnline : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40024E2")]
	[SerializeField]
	private GameObject _target;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40024E3")]
	[SerializeField]
	private bool _showLocal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x40024E4")]
	[SerializeField]
	private bool _showClient;

	[Cpp2IlInjected.FieldOffset(Offset = "0x22")]
	[Cpp2IlInjected.Token(Token = "0x40024E5")]
	[SerializeField]
	private bool _showServer;

	[Cpp2IlInjected.Token(Token = "0x1700047D")]
	public GameObject Target
	{
		[Cpp2IlInjected.Token(Token = "0x6002C17")]
		[Cpp2IlInjected.Address(RVA = "0x661F60", Offset = "0x660F60", VA = "0x180661F60")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002C18")]
	[Cpp2IlInjected.Address(RVA = "0x662090", Offset = "0x661090", VA = "0x180662090")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002C19")]
	[Cpp2IlInjected.Address(RVA = "0x6622C0", Offset = "0x6612C0", VA = "0x1806622C0")]
	public bool Check()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002C1A")]
	[Cpp2IlInjected.Address(RVA = "0x662380", Offset = "0x661380", VA = "0x180662380")]
	public DisableIfOnline()
	{
	}
}
