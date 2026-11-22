using System.Runtime.InteropServices;
using CoreNet.StateSync.Routers;
using Cpp2IlInjected;
using GB.Networking.Router;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000EB")]
public class PhysicAudioEmitter : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20000EC")]
	public enum ImpactState
	{
		[Cpp2IlInjected.Token(Token = "0x40003B7")]
		None,
		[Cpp2IlInjected.Token(Token = "0x40003B8")]
		Soft,
		[Cpp2IlInjected.Token(Token = "0x40003B9")]
		Hard
	}

	[Cpp2IlInjected.Token(Token = "0x40003AD")]
	public static readonly int MAX_COLLISION_POINTS;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003AE")]
	public PhysicsAudioData audioData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40003AF")]
	private float enableTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40003B0")]
	private float retriggerDelay;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40003B1")]
	private AudioClip currentImpactClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40003B2")]
	private Vector3[] collisionPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40003B3")]
	[SerializeField]
	public RigidbodySyncRouter Sync;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40003B4")]
	[SerializeField]
	public PhysicsAudioRouter AudioRouter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40003B5")]
	[HideInInspector]
	public ImpactState currentImpactState;

	[Cpp2IlInjected.Token(Token = "0x60004DE")]
	[Cpp2IlInjected.Address(RVA = "0x5433E0", Offset = "0x5423E0", VA = "0x1805433E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004DF")]
	[Cpp2IlInjected.Address(RVA = "0x543670", Offset = "0x542670", VA = "0x180543670")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E0")]
	[Cpp2IlInjected.Address(RVA = "0x5437F0", Offset = "0x5427F0", VA = "0x1805437F0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E1")]
	[Cpp2IlInjected.Address(RVA = "0x5439D0", Offset = "0x5429D0", VA = "0x1805439D0")]
	public void OnReset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E2")]
	[Cpp2IlInjected.Address(RVA = "0x543AD0", Offset = "0x542AD0", VA = "0x180543AD0")]
	public void UpdateImpl()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E3")]
	[Cpp2IlInjected.Address(RVA = "0x543BB0", Offset = "0x542BB0", VA = "0x180543BB0")]
	private void ImpactSoundCheck(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E4")]
	[Cpp2IlInjected.Address(RVA = "0x543F60", Offset = "0x542F60", VA = "0x180543F60")]
	public void ImpactSoundCheck(float magnitude, Vector3 position, [Optional] Vector3[] contactPoints, int count = 0)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E5")]
	[Cpp2IlInjected.Address(RVA = "0x5447C0", Offset = "0x5437C0", VA = "0x1805447C0")]
	private void SetImpactState(ImpactState newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E6")]
	[Cpp2IlInjected.Address(RVA = "0x5447D0", Offset = "0x5437D0", VA = "0x1805447D0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004E7")]
	[Cpp2IlInjected.Address(RVA = "0x5447F0", Offset = "0x5437F0", VA = "0x1805447F0")]
	public PhysicAudioEmitter()
	{
	}
}
