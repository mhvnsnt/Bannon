using Cpp2IlInjected;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A4")]
public class AudioBoxLabel : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DDF")]
	[SerializeField]
	private TextMeshProUGUI _nameBar;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DE0")]
	[SerializeField]
	private PhysicAudioEmitter _emitter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DE1")]
	private Color boxCol;

	[Cpp2IlInjected.Token(Token = "0x6000DD0")]
	[Cpp2IlInjected.Address(RVA = "0x7B9B90", Offset = "0x7B8B90", VA = "0x1807B9B90")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD1")]
	[Cpp2IlInjected.Address(RVA = "0x7B9E70", Offset = "0x7B8E70", VA = "0x1807B9E70")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD2")]
	[Cpp2IlInjected.Address(RVA = "0x7BA630", Offset = "0x7B9630", VA = "0x1807BA630")]
	public AudioBoxLabel()
	{
	}
}
