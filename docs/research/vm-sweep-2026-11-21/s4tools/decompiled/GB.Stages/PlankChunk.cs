using Audio;
using Cpp2IlInjected;
using Femur;
using UnityEngine;

namespace GB.Stages;

[Cpp2IlInjected.Token(Token = "0x2000529")]
public class PlankChunk : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001A8A")]
	[SerializeField]
	public Collider[] triggerCollRefs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001A8B")]
	[SerializeField]
	public Joint jointRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001A8C")]
	[SerializeField]
	private bool FallActive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001A8D")]
	[SerializeField]
	private AudioClip[] onPlankFallClip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001A8E")]
	[SerializeField]
	private float volume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001A8F")]
	[Tooltip("Percentage chance to fall on trigger touch (0.0 -> 1.0)")]
	[SerializeField]
	private float breakChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001A90")]
	[SerializeField]
	private float spatialBlend;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4001A91")]
	private bool fallen;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001A92")]
	private PierManager managerRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001A93")]
	private Rigidbody cachedRB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001A94")]
	private AudioController.PooledAudioSource _usingSource;

	[Cpp2IlInjected.Token(Token = "0x6001D6B")]
	[Cpp2IlInjected.Address(RVA = "0x52FC00", Offset = "0x52EC00", VA = "0x18052FC00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D6C")]
	[Cpp2IlInjected.Address(RVA = "0x52FC40", Offset = "0x52EC40", VA = "0x18052FC40")]
	public void Initialise(PierManager manager)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D6D")]
	[Cpp2IlInjected.Address(RVA = "0x52FD70", Offset = "0x52ED70", VA = "0x18052FD70")]
	public void BlockFalling()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D6E")]
	[Cpp2IlInjected.Address(RVA = "0x52FF00", Offset = "0x52EF00", VA = "0x18052FF00")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D6F")]
	[Cpp2IlInjected.Address(RVA = "0x52FF20", Offset = "0x52EF20", VA = "0x18052FF20")]
	private void OnBeastTrigger(Actor beast)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001D70")]
	[Cpp2IlInjected.Address(RVA = "0x530210", Offset = "0x52F210", VA = "0x180530210")]
	public PlankChunk()
	{
	}
}
