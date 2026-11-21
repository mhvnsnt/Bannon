using System.Collections.Generic;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Billboard;

[Cpp2IlInjected.Token(Token = "0x200053E")]
[NetworkSettings(channel = 1, sendInterval = 0f)]
public class BillboardStartModifier : NetworkBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001B2C")]
	public float EscalationFactor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001B2D")]
	[SerializeField]
	private AnimationCurve TestCurve;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001B2E")]
	[SerializeField]
	private List<Material> boardMaterials;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001B2F")]
	[SerializeField]
	private List<MeshRenderer> boardPanels;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001B30")]
	[SerializeField]
	private float HidePanelChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4001B31")]
	[SerializeField]
	private float FixedBoardChance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001B32")]
	private int SelectedMaterial;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4001B33")]
	[SyncVar(hook = "SetRandomSeed")]
	private int RandomSeed;

	[Cpp2IlInjected.Token(Token = "0x17000291")]
	public int NetworkRandomSeed
	{
		[Cpp2IlInjected.Token(Token = "0x6001E0B")]
		[Cpp2IlInjected.Address(RVA = "0x55E6D0", Offset = "0x55D6D0", VA = "0x18055E6D0")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6001E0C")]
		[Cpp2IlInjected.Address(RVA = "0x55E6E0", Offset = "0x55D6E0", VA = "0x18055E6E0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001E01")]
	[Cpp2IlInjected.Address(RVA = "0x55DD00", Offset = "0x55CD00", VA = "0x18055DD00")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E02")]
	[Cpp2IlInjected.Address(RVA = "0x55DE60", Offset = "0x55CE60", VA = "0x18055DE60")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E03")]
	[Cpp2IlInjected.Address(RVA = "0x55DFC0", Offset = "0x55CFC0", VA = "0x18055DFC0")]
	private void RunStartModifier()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E04")]
	[Cpp2IlInjected.Address(RVA = "0x55E050", Offset = "0x55D050", VA = "0x18055E050")]
	private void SetSelectedMaterial(int selectedMaterial)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E05")]
	[Cpp2IlInjected.Address(RVA = "0x55E190", Offset = "0x55D190", VA = "0x18055E190")]
	private void SetRandomSeed(int randomSeed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E06")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void DropRandomPanel()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E07")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void DropPanel(GameObject panel)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E08")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void DropPanelByID(int id)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E09")]
	[Cpp2IlInjected.Address(RVA = "0x55E5C0", Offset = "0x55D5C0", VA = "0x18055E5C0")]
	public BillboardStartModifier()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E0A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E0D")]
	[Cpp2IlInjected.Address(RVA = "0x4AF8A0", Offset = "0x4AE8A0", VA = "0x1804AF8A0", Slot = "20")]
	public override int GetNetworkChannel()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E0E")]
	[Cpp2IlInjected.Address(RVA = "0x425CC0", Offset = "0x424CC0", VA = "0x180425CC0", Slot = "21")]
	public override float GetNetworkSendInterval()
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E0F")]
	[Cpp2IlInjected.Address(RVA = "0x55E7D0", Offset = "0x55D7D0", VA = "0x18055E7D0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001E10")]
	[Cpp2IlInjected.Address(RVA = "0x55E860", Offset = "0x55D860", VA = "0x18055E860", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001E11")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
