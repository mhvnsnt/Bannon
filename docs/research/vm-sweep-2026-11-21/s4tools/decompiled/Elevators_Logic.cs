using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000234")]
public class Elevators_Logic : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000235")]
	public enum State
	{
		[Cpp2IlInjected.Token(Token = "0x4000AF6")]
		Stop,
		[Cpp2IlInjected.Token(Token = "0x4000AF7")]
		Idle,
		[Cpp2IlInjected.Token(Token = "0x4000AF8")]
		Move,
		[Cpp2IlInjected.Token(Token = "0x4000AF9")]
		Malfunction,
		[Cpp2IlInjected.Token(Token = "0x4000AFA")]
		Break,
		[Cpp2IlInjected.Token(Token = "0x4000AFB")]
		Fall,
		[Cpp2IlInjected.Token(Token = "0x4000AFC")]
		Hanging,
		[Cpp2IlInjected.Token(Token = "0x4000AFD")]
		Detatch
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000AEC")]
	public Elevators_Chunk[] chunks;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000AED")]
	public Elevators_Car[] cars;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000AEE")]
	public float minMalfunctionTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4000AEF")]
	public float maxMalfunctionTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000AF0")]
	public State state;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4000AF1")]
	public float chunksSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000AF2")]
	private float malfunctionTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4000AF3")]
	private bool chunksStopped;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3D")]
	[Cpp2IlInjected.Token(Token = "0x4000AF4")]
	private bool carsStopped;

	[Cpp2IlInjected.Token(Token = "0x6000B7D")]
	[Cpp2IlInjected.Address(RVA = "0x788010", Offset = "0x787010", VA = "0x180788010")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B7E")]
	[Cpp2IlInjected.Address(RVA = "0x788150", Offset = "0x787150", VA = "0x180788150")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B7F")]
	[Cpp2IlInjected.Address(RVA = "0x788B10", Offset = "0x787B10", VA = "0x180788B10")]
	[ContextMenu("Force Malfunction")]
	private void TriggerMalfunction()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B80")]
	[Cpp2IlInjected.Address(RVA = "0x788C10", Offset = "0x787C10", VA = "0x180788C10")]
	private void Restart()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B81")]
	[Cpp2IlInjected.Address(RVA = "0x788F00", Offset = "0x787F00", VA = "0x180788F00")]
	[ContextMenu("Force Stop")]
	private void Stop()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B82")]
	[Cpp2IlInjected.Address(RVA = "0x788F60", Offset = "0x787F60", VA = "0x180788F60")]
	[ContextMenu("Force Fall")]
	private void Fall()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B83")]
	[Cpp2IlInjected.Address(RVA = "0x788FB0", Offset = "0x787FB0", VA = "0x180788FB0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000B84")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public Elevators_Logic()
	{
	}
}
