using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x2000125")]
public class JointInterpolator : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000498")]
	public Transform ForwardTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000499")]
	public Transform UpTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400049A")]
	public Transform Parent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400049B")]
	public Vector3 RotationalOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400049C")]
	private NetworkBehaviour _NetBehaviour;

	[Cpp2IlInjected.Token(Token = "0x6000606")]
	[Cpp2IlInjected.Address(RVA = "0x6A92C0", Offset = "0x6A82C0", VA = "0x1806A92C0")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000607")]
	[Cpp2IlInjected.Address(RVA = "0x6A9480", Offset = "0x6A8480", VA = "0x1806A9480")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000608")]
	[Cpp2IlInjected.Address(RVA = "0x6A9490", Offset = "0x6A8490", VA = "0x1806A9490")]
	private void TryConfigureRigidbody()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000609")]
	[Cpp2IlInjected.Address(RVA = "0x6A95B0", Offset = "0x6A85B0", VA = "0x1806A95B0")]
	private void SetParent()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600060A")]
	[Cpp2IlInjected.Address(RVA = "0x6A9630", Offset = "0x6A8630", VA = "0x1806A9630")]
	private void UpdateInterpolation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600060B")]
	[Cpp2IlInjected.Address(RVA = "0x6A9D50", Offset = "0x6A8D50", VA = "0x1806A9D50")]
	private bool ShouldInterpolate()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600060C")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public JointInterpolator()
	{
	}
}
