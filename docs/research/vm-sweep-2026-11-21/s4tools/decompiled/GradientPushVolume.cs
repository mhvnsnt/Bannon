using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001CC")]
public class GradientPushVolume : PushVolume
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x40007AB")]
	[Tooltip("By Default, the gradient is more powerful at the bottom, and weaker at the top. Enable this to flip these values")]
	public bool InvertForce;

	[Cpp2IlInjected.FieldOffset(Offset = "0x71")]
	[Cpp2IlInjected.Token(Token = "0x40007AC")]
	public bool ApplyToSpecifiedPoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x40007AD")]
	public float MinimumForceMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x40007AE")]
	[SerializeField]
	private bool shouldEnableSpashSystem;

	[Cpp2IlInjected.FieldOffset(Offset = "0x79")]
	[Cpp2IlInjected.Token(Token = "0x40007AF")]
	[SerializeField]
	private bool useForceFluctuation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x7C")]
	[Cpp2IlInjected.Token(Token = "0x40007B0")]
	[SerializeField]
	private float fluctuationPercentage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x40007B1")]
	[SerializeField]
	private float fluctuationPeriod;

	[Cpp2IlInjected.FieldOffset(Offset = "0x84")]
	[Cpp2IlInjected.Token(Token = "0x40007B2")]
	[SerializeField]
	private float minimumVelocitySplash;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x40007B3")]
	[SerializeField]
	private AudioBlast onEnterSplashSound;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x40007B4")]
	[SerializeField]
	private GameObject[] splashParticlesInPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x40007B5")]
	private float lastFluxTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x40007B6")]
	private float thisFrameForceFlux;

	[Cpp2IlInjected.Token(Token = "0x6000950")]
	[Cpp2IlInjected.Address(RVA = "0x7498E0", Offset = "0x7488E0", VA = "0x1807498E0")]
	protected new void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000951")]
	[Cpp2IlInjected.Address(RVA = "0x7498F0", Offset = "0x7488F0", VA = "0x1807498F0")]
	private void OnTriggerEnter(Collider other)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000952")]
	[Cpp2IlInjected.Address(RVA = "0x74A040", Offset = "0x749040", VA = "0x18074A040", Slot = "5")]
	protected override void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000953")]
	[Cpp2IlInjected.Address(RVA = "0x74A130", Offset = "0x749130", VA = "0x18074A130", Slot = "6")]
	protected override void ApplyForce(Rigidbody rb, Transform t, PushVolumeClient client)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000954")]
	[Cpp2IlInjected.Address(RVA = "0x74AF90", Offset = "0x749F90", VA = "0x18074AF90")]
	private GameObject SelectAvailableParticleSystem()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000955")]
	[Cpp2IlInjected.Address(RVA = "0x74B140", Offset = "0x74A140", VA = "0x18074B140")]
	public GradientPushVolume()
	{
	}
}
