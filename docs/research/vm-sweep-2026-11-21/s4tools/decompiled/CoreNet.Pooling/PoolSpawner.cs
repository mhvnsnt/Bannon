using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;

namespace CoreNet.Pooling;

[Cpp2IlInjected.Token(Token = "0x2000395")]
[RequireComponent(typeof(Pool))]
public class PoolSpawner : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400149D")]
	public float DelayMin;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x400149E")]
	public float DelayMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400149F")]
	public Vector3 RandomSpawnOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40014A0")]
	private Pool _Pool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40014A1")]
	private float _timeSinceSpawn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x40014A2")]
	private float _nextSpawnTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40014A3")]
	private bool _subscribedToModel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x40014A4")]
	[SerializeField]
	private bool _spawnStarted;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x40014A5")]
	private bool _gameStarted;

	[Cpp2IlInjected.Token(Token = "0x17000190")]
	public bool AutoSpawns
	{
		[Cpp2IlInjected.Token(Token = "0x600132E")]
		[Cpp2IlInjected.Address(RVA = "0x485B10", Offset = "0x484B10", VA = "0x180485B10")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000191")]
	public bool SpawnStarter
	{
		[Cpp2IlInjected.Token(Token = "0x600132F")]
		[Cpp2IlInjected.Address(RVA = "0x485B30", Offset = "0x484B30", VA = "0x180485B30")]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x6001330")]
		[Cpp2IlInjected.Address(RVA = "0x485B40", Offset = "0x484B40", VA = "0x180485B40")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001331")]
	[Cpp2IlInjected.Address(RVA = "0x485B50", Offset = "0x484B50", VA = "0x180485B50")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001332")]
	[Cpp2IlInjected.Address(RVA = "0x485D70", Offset = "0x484D70", VA = "0x180485D70")]
	private void GameStateCheck(NetInt newState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001333")]
	[Cpp2IlInjected.Address(RVA = "0x485DA0", Offset = "0x484DA0", VA = "0x180485DA0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001334")]
	[Cpp2IlInjected.Address(RVA = "0x485E80", Offset = "0x484E80", VA = "0x180485E80")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001335")]
	[Cpp2IlInjected.Address(RVA = "0x485F40", Offset = "0x484F40", VA = "0x180485F40")]
	private void AutoSpawnCheck()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001336")]
	[Cpp2IlInjected.Address(RVA = "0x485FB0", Offset = "0x484FB0", VA = "0x180485FB0")]
	private bool CanSpawn()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001337")]
	[Cpp2IlInjected.Address(RVA = "0x485FD0", Offset = "0x484FD0", VA = "0x180485FD0")]
	private bool SpawnItem()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001338")]
	[Cpp2IlInjected.Address(RVA = "0x486360", Offset = "0x485360", VA = "0x180486360")]
	public bool ForceSpawn()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001339")]
	[Cpp2IlInjected.Address(RVA = "0x486370", Offset = "0x485370", VA = "0x180486370")]
	public bool TrySpawn()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600133A")]
	[Cpp2IlInjected.Address(RVA = "0x486390", Offset = "0x485390", VA = "0x180486390")]
	public void OnDrawGizmosSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600133B")]
	[Cpp2IlInjected.Address(RVA = "0x486520", Offset = "0x485520", VA = "0x180486520")]
	public PoolSpawner()
	{
	}
}
