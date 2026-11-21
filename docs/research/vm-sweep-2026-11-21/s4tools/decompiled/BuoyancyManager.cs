using System.Collections.Generic;
using Cpp2IlInjected;
using Stages._Prototype.Scripts;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20001C8")]
public class BuoyancyManager : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20001C9")]
	public struct RegisteredLiquid
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40007A3")]
		public Liquid liquid;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40007A4")]
		public Collider collider;

		[Cpp2IlInjected.Token(Token = "0x600094C")]
		[Cpp2IlInjected.Address(RVA = "0x61B260", Offset = "0x61A260", VA = "0x18061B260")]
		public RegisteredLiquid(Liquid liquid, Collider collider)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400079C")]
	private List<SimpleBuoyancy> simpleBuoyancies;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400079D")]
	private List<SimpleBuoyancy> simpleBuoyanciesEven;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400079E")]
	private List<SimpleBuoyancy> simpleBuoyanciesOdd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400079F")]
	private bool oddPass;

	[Cpp2IlInjected.Token(Token = "0x40007A0")]
	private static BuoyancyManager _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40007A1")]
	public List<RegisteredLiquid> AllLiquids;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40007A2")]
	private Dictionary<Collider, SimpleBuoyancyCollider> BuoyancyColliders;

	[Cpp2IlInjected.Token(Token = "0x170000DB")]
	public static BuoyancyManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x600093C")]
		[Cpp2IlInjected.Address(RVA = "0x748560", Offset = "0x747560", VA = "0x180748560")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x600093D")]
		[Cpp2IlInjected.Address(RVA = "0x7485A0", Offset = "0x7475A0", VA = "0x1807485A0")]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600093B")]
	[Cpp2IlInjected.Address(RVA = "0x748520", Offset = "0x747520", VA = "0x180748520")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600093E")]
	[Cpp2IlInjected.Address(RVA = "0x7488E0", Offset = "0x7478E0", VA = "0x1807488E0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600093F")]
	[Cpp2IlInjected.Address(RVA = "0x748A00", Offset = "0x747A00", VA = "0x180748A00")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000940")]
	[Cpp2IlInjected.Address(RVA = "0x748BB0", Offset = "0x747BB0", VA = "0x180748BB0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000941")]
	[Cpp2IlInjected.Address(RVA = "0x748CD0", Offset = "0x747CD0", VA = "0x180748CD0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000942")]
	[Cpp2IlInjected.Address(RVA = "0x748E80", Offset = "0x747E80", VA = "0x180748E80")]
	public void AddLiquid(Liquid liquid)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000943")]
	[Cpp2IlInjected.Address(RVA = "0x748F70", Offset = "0x747F70", VA = "0x180748F70")]
	public void RemoveLiquid(Liquid liquid)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000944")]
	[Cpp2IlInjected.Address(RVA = "0x7491F0", Offset = "0x7481F0", VA = "0x1807491F0")]
	public void AddSimpleBuoyancy(SimpleBuoyancy simpleBuoyancy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000945")]
	[Cpp2IlInjected.Address(RVA = "0x749290", Offset = "0x748290", VA = "0x180749290")]
	public void RemoveSimpleBuoyancy(SimpleBuoyancy simpleBuoyancy)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000946")]
	[Cpp2IlInjected.Address(RVA = "0x7492F0", Offset = "0x7482F0", VA = "0x1807492F0")]
	public void AddBuoyancyCollider(Collider physicsCollider, SimpleBuoyancyCollider buoyancyCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000947")]
	[Cpp2IlInjected.Address(RVA = "0x749370", Offset = "0x748370", VA = "0x180749370")]
	public void RemoveBuoyancyCollider(Collider physicsCollider)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000948")]
	[Cpp2IlInjected.Address(RVA = "0x7493D0", Offset = "0x7483D0", VA = "0x1807493D0")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000949")]
	[Cpp2IlInjected.Address(RVA = "0x749490", Offset = "0x748490", VA = "0x180749490")]
	public SimpleBuoyancyCollider GetBuoyancyCollider(Collider collider)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600094A")]
	[Cpp2IlInjected.Address(RVA = "0x749530", Offset = "0x748530", VA = "0x180749530")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600094B")]
	[Cpp2IlInjected.Address(RVA = "0x749580", Offset = "0x748580", VA = "0x180749580")]
	public BuoyancyManager()
	{
	}
}
