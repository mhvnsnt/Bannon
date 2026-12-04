using Cpp2IlInjected;
using Femur;
using GB.Game.Critters;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x20002AC")]
public class NaughtyPlayersPunisher : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000E19")]
	public float tickRate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4000E1A")]
	[Space]
	public float allowedNaughtyTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000E1B")]
	public float variance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x4000E1C")]
	public float reductionAfterTriggering;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000E1D")]
	[Header("Playable Areas")]
	[Space]
	public bool punishPlayersBelowPlayArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000E1E")]
	public float lowestPlayableHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000E1F")]
	[Space]
	public bool punishPlayersAbovePlayArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000E20")]
	public float highestPlayableHeight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000E21")]
	[Space]
	public bool punishPlayersInNaughtyZones;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000E22")]
	public Transform[] naughtyZones;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000E23")]
	[Header("Punishments")]
	[Space]
	public bool disableGrip;

	[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
	[Cpp2IlInjected.Token(Token = "0x4000E24")]
	[Space]
	public bool useBirds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4000E25")]
	public int minBirds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000E26")]
	public int maxBirds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000E27")]
	[Space]
	public bool useRats;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000E28")]
	public int minRats;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5C")]
	[Cpp2IlInjected.Token(Token = "0x4000E29")]
	public int maxRats;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000E2A")]
	[Space]
	public bool useFish;

	[Cpp2IlInjected.FieldOffset(Offset = "0x64")]
	[Cpp2IlInjected.Token(Token = "0x4000E2B")]
	public int minFish;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000E2C")]
	public int maxFish;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000E2D")]
	private Actor[] actors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000E2E")]
	private float[] naughtyPlayerTimers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4000E2F")]
	private BirdActor[] birds;

	[Cpp2IlInjected.Token(Token = "0x6000DEB")]
	[Cpp2IlInjected.Address(RVA = "0x7BEA60", Offset = "0x7BDA60", VA = "0x1807BEA60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DEC")]
	[Cpp2IlInjected.Address(RVA = "0x7BEAF0", Offset = "0x7BDAF0", VA = "0x1807BEAF0")]
	private void FindActors()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DED")]
	[Cpp2IlInjected.Address(RVA = "0x7BEBC0", Offset = "0x7BDBC0", VA = "0x1807BEBC0")]
	private void FindBirds()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DEE")]
	[Cpp2IlInjected.Address(RVA = "0x7BED30", Offset = "0x7BDD30", VA = "0x1807BED30")]
	private void FindNaughtyPlayers()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000DEF")]
	[Cpp2IlInjected.Address(RVA = "0x54BAF0", Offset = "0x54AAF0", VA = "0x18054BAF0")]
	public NaughtyPlayersPunisher()
	{
	}
}
