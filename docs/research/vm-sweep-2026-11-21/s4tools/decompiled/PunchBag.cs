using Cpp2IlInjected;
using TMPro;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002A5")]
public class PunchBag : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002A6")]
	public enum DamageState
	{
		[Cpp2IlInjected.Token(Token = "0x4000E03")]
		normal,
		[Cpp2IlInjected.Token(Token = "0x4000E04")]
		special,
		[Cpp2IlInjected.Token(Token = "0x4000E05")]
		falling
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000DE2")]
	public float damageMinimumVelocity;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000DE3")]
	public float damageModifier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000DE4")]
	public float damageSpamCounter;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000DE5")]
	public DamageState damageState;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000DE6")]
	public float knockoutThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000DE7")]
	public float painThreshold;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000DE8")]
	public float health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000DE9")]
	public float maxHealth;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000DEA")]
	public float healthRegeneration;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000DEB")]
	public float healthDamage;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000DEC")]
	public bool unconscious;

	[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
	[Cpp2IlInjected.Token(Token = "0x4000DED")]
	public float unconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000DEE")]
	public float maxUnconsciousTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000DEF")]
	public TextMeshProUGUI healthText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000DF0")]
	public TextMeshProUGUI damageText1;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000DF1")]
	public TextMeshProUGUI damageText2;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000DF2")]
	public TextMeshProUGUI damageText3;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000DF3")]
	public TextMeshProUGUI damageText4;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000DF4")]
	public TextMeshProUGUI damageText5;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000DF5")]
	public TextMeshProUGUI averageText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4000DF6")]
	public TextMeshProUGUI damagePerSecondText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4000DF7")]
	public TextMeshProUGUI hitsPerSecondText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4000DF8")]
	public LineRenderer line;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4000DF9")]
	private float dmg1;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA4")]
	[Cpp2IlInjected.Token(Token = "0x4000DFA")]
	private float dmg2;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4000DFB")]
	private float dmg3;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x4000DFC")]
	private float dmg4;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4000DFD")]
	private float dmg5;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB4")]
	[Cpp2IlInjected.Token(Token = "0x4000DFE")]
	public bool scrollLine;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB5")]
	[Cpp2IlInjected.Token(Token = "0x4000DFF")]
	private bool ticked;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4000E00")]
	public float damagePerSecond;

	[Cpp2IlInjected.FieldOffset(Offset = "0xBC")]
	[Cpp2IlInjected.Token(Token = "0x4000E01")]
	public float hitsPerSecond;

	[Cpp2IlInjected.Token(Token = "0x6000DD3")]
	[Cpp2IlInjected.Address(RVA = "0x7BA680", Offset = "0x7B9680", VA = "0x1807BA680")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD4")]
	[Cpp2IlInjected.Address(RVA = "0x7BA910", Offset = "0x7B9910", VA = "0x1807BA910")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD5")]
	[Cpp2IlInjected.Address(RVA = "0x7BA9A0", Offset = "0x7B99A0", VA = "0x1807BA9A0")]
	private void DPS()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD6")]
	[Cpp2IlInjected.Address(RVA = "0x7BA9B0", Offset = "0x7B99B0", VA = "0x1807BA9B0")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD7")]
	[Cpp2IlInjected.Address(RVA = "0x7BABB0", Offset = "0x7B9BB0", VA = "0x1807BABB0")]
	private void DamageCheck(InteractableObject collisionInteractable, Transform collisionTransform, Rigidbody collisionRigidbody, Collider collisionCollider, Collision collision, Vector3 relativeVelocity, float velocityMagnitude)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD8")]
	[Cpp2IlInjected.Address(RVA = "0x7BBBF0", Offset = "0x7BABF0", VA = "0x1807BBBF0")]
	public void UpdateHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DD9")]
	[Cpp2IlInjected.Address(RVA = "0x7BBD00", Offset = "0x7BAD00", VA = "0x1807BBD00")]
	public void CheckConscious()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DDA")]
	[Cpp2IlInjected.Address(RVA = "0x7BBE20", Offset = "0x7BAE20", VA = "0x1807BBE20")]
	public void UpdateDamage(float damage)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DDB")]
	[Cpp2IlInjected.Address(RVA = "0x7BC570", Offset = "0x7BB570", VA = "0x1807BC570")]
	private void Tick()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DDC")]
	[Cpp2IlInjected.Address(RVA = "0x7BC8B0", Offset = "0x7BB8B0", VA = "0x1807BC8B0")]
	private void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DDD")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public PunchBag()
	{
	}
}
