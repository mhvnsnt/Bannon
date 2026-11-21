using Cpp2IlInjected;
using UnityEngine;

namespace GB.Game;

[Cpp2IlInjected.Token(Token = "0x200062C")]
public class KillVolumeChecker : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001FF1")]
	private int killVolumeLayer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001FF2")]
	private IKillTriggered[] killTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001FF3")]
	private KillVolumeEvent _triggerEvent;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001FF4")]
	[SerializeField]
	private GameObject _scanObject;

	[Cpp2IlInjected.Token(Token = "0x170003BF")]
	private bool HasTriggers
	{
		[Cpp2IlInjected.Token(Token = "0x6002599")]
		[Cpp2IlInjected.Address(RVA = "0x5EB240", Offset = "0x5EA240", VA = "0x1805EB240")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600259A")]
	[Cpp2IlInjected.Address(RVA = "0x5EB260", Offset = "0x5EA260", VA = "0x1805EB260")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600259B")]
	[Cpp2IlInjected.Address(RVA = "0x5EB400", Offset = "0x5EA400", VA = "0x1805EB400")]
	private void OnTriggerEnter(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600259C")]
	[Cpp2IlInjected.Address(RVA = "0x5EB650", Offset = "0x5EA650", VA = "0x1805EB650")]
	private void TriggerEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600259D")]
	[Cpp2IlInjected.Address(RVA = "0x5EB6E0", Offset = "0x5EA6E0", VA = "0x1805EB6E0")]
	private void KillVolumeCheck(Collider otherCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600259E")]
	[Cpp2IlInjected.Address(RVA = "0x5EB8A0", Offset = "0x5EA8A0", VA = "0x1805EB8A0")]
	public KillVolumeChecker()
	{
	}
}
