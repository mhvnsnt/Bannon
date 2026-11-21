using Audio;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20000EE")]
public class SurfaceOrAirDragEmitter : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40003BC")]
	public AudioClip airDragSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40003BD")]
	public AudioClip surfaceDragSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40003BE")]
	private Rigidbody _rigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40003BF")]
	private bool onSurface;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40003C0")]
	private AudioController.PooledAudioSource surfaceDragAudioSource;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40003C1")]
	private AudioController.PooledAudioSource airDragAudioSource;

	[Cpp2IlInjected.Token(Token = "0x60004EF")]
	[Cpp2IlInjected.Address(RVA = "0x544EA0", Offset = "0x543EA0", VA = "0x180544EA0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F0")]
	[Cpp2IlInjected.Address(RVA = "0x544F30", Offset = "0x543F30", VA = "0x180544F30")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F1")]
	[Cpp2IlInjected.Address(RVA = "0x545010", Offset = "0x544010", VA = "0x180545010")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F2")]
	[Cpp2IlInjected.Address(RVA = "0x485750", Offset = "0x484750", VA = "0x180485750")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F3")]
	[Cpp2IlInjected.Address(RVA = "0x4EA5E0", Offset = "0x4E95E0", VA = "0x1804EA5E0")]
	private void OnCollisionExit(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60004F4")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public SurfaceOrAirDragEmitter()
	{
	}
}
