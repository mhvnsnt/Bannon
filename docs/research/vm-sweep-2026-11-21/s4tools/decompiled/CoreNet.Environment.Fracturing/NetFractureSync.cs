using System.Collections.Generic;
using System.Runtime.CompilerServices;
using Audio;
using Cpp2IlInjected;
using GB.Achievements;
using UnityEngine;

namespace CoreNet.Environment.Fracturing;

[Cpp2IlInjected.Token(Token = "0x200039D")]
public class NetFractureSync : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40014CB")]
	[SerializeField]
	private NetFractureRouter ParentRouter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40014CC")]
	[SerializeField]
	private GameObject ParentCheckRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40014CD")]
	[SerializeField]
	private float FractureRequiredForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014CE")]
	[SerializeField]
	private GameObject[] PostFractureObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40014CF")]
	[SerializeField]
	private bool CarryOverFractureForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x39")]
	[Cpp2IlInjected.Token(Token = "0x40014D0")]
	[SerializeField]
	private bool SimulateFragmentsServerside;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40014D1")]
	public AudioClip FractureAudioClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40014D2")]
	public AudioMixerController.MixerGroup MixerGroup;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40014D3")]
	private List<Rigidbody> PostFractureRBs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40014D4")]
	private bool _hasFractured;

	[Cpp2IlInjected.Token(Token = "0x14000032")]
	public event PostCondition.Condition AdditionalOnFracture
	{
		[Cpp2IlInjected.Token(Token = "0x6001357")]
		[Cpp2IlInjected.Address(RVA = "0x487AE0", Offset = "0x486AE0", VA = "0x180487AE0")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6001358")]
		[Cpp2IlInjected.Address(RVA = "0x487B70", Offset = "0x486B70", VA = "0x180487B70")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001359")]
	[Cpp2IlInjected.Address(RVA = "0x487C00", Offset = "0x486C00", VA = "0x180487C00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135A")]
	[Cpp2IlInjected.Address(RVA = "0x487DF0", Offset = "0x486DF0", VA = "0x180487DF0")]
	private void OnCollisionEnter(Collision other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135B")]
	[Cpp2IlInjected.Address(RVA = "0x488000", Offset = "0x487000", VA = "0x180488000")]
	public void TriggerFracture(Vector3 centre, float force)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135C")]
	[Cpp2IlInjected.Address(RVA = "0x488860", Offset = "0x487860", VA = "0x180488860")]
	public void AutoScanChildren()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135D")]
	[Cpp2IlInjected.Address(RVA = "0x488C40", Offset = "0x487C40", VA = "0x180488C40")]
	public void ScanGORBList()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135E")]
	[Cpp2IlInjected.Address(RVA = "0x488E20", Offset = "0x487E20", VA = "0x180488E20")]
	public void SetPostFractureObjects(GameObject[] children)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600135F")]
	[Cpp2IlInjected.Address(RVA = "0x488E30", Offset = "0x487E30", VA = "0x180488E30")]
	public void ForceRBScan()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001360")]
	[Cpp2IlInjected.Address(RVA = "0x488E40", Offset = "0x487E40", VA = "0x180488E40")]
	public NetFractureSync()
	{
	}
}
