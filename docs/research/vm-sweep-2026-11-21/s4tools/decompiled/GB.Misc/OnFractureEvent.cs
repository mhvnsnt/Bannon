using CoreNet.Environment.Fracturing;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.Events;

namespace GB.Misc;

[Cpp2IlInjected.Token(Token = "0x20005A8")]
public class OnFractureEvent : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001D5F")]
	[SerializeField]
	private NetFractureSync[] _fractureSync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001D60")]
	[SerializeField]
	private UnityEvent _onFracture;

	[Cpp2IlInjected.Token(Token = "0x60021CF")]
	[Cpp2IlInjected.Address(RVA = "0x5A7AC0", Offset = "0x5A6AC0", VA = "0x1805A7AC0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021D0")]
	[Cpp2IlInjected.Address(RVA = "0x5A7C90", Offset = "0x5A6C90", VA = "0x1805A7C90")]
	private void Destroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60021D1")]
	[Cpp2IlInjected.Address(RVA = "0x5A7E60", Offset = "0x5A6E60", VA = "0x1805A7E60")]
	private bool FractureSync_AdditionalOnFracture(Actor beastRef)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60021D2")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public OnFractureEvent()
	{
	}
}
