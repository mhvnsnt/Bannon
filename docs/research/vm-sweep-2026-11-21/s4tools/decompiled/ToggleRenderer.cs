using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Serialization;

[Cpp2IlInjected.Token(Token = "0x20002D5")]
public class ToggleRenderer : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000FAA")]
	[FormerlySerializedAs("renderer")]
	public Renderer toggleRenderer;

	[Cpp2IlInjected.Token(Token = "0x6000EB8")]
	[Cpp2IlInjected.Address(RVA = "0x7DF120", Offset = "0x7DE120", VA = "0x1807DF120")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EB9")]
	[Cpp2IlInjected.Address(RVA = "0x7DF1B0", Offset = "0x7DE1B0", VA = "0x1807DF1B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EBA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public ToggleRenderer()
	{
	}
}
