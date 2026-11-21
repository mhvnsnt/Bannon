using CoreNet.Pooling;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x2000532")]
public class TrackMover : PooledLocalItem
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001ADC")]
	[HideInInspector]
	public float movementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001ADD")]
	[HideInInspector]
	public Vector3 endPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001ADE")]
	private Rigidbody thisRigidbody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001ADF")]
	[Header("Spawn Logic")]
	public Vector3 trackSectionOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001AE0")]
	[SerializeField]
	private TrackPool.Direction[] _spawnOptions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001AE1")]
	[SerializeField]
	[Header("Random Logic")]
	private GameObject[] _props;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001AE2")]
	[SerializeField]
	private byte _maxProps;

	[Cpp2IlInjected.FieldOffset(Offset = "0x69")]
	[Cpp2IlInjected.Token(Token = "0x4001AE3")]
	private byte _syncTag;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001AE4")]
	[SerializeField]
	private TrackNode[] _connections;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001AE5")]
	private bool _gameStarted;

	[Cpp2IlInjected.Token(Token = "0x17000285")]
	public Rigidbody CachedRigidbody
	{
		[Cpp2IlInjected.Token(Token = "0x6001DAA")]
		[Cpp2IlInjected.Address(RVA = "0x3BED90", Offset = "0x3BDD90", VA = "0x1803BED90")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000286")]
	public byte SyncTag
	{
		[Cpp2IlInjected.Token(Token = "0x6001DAB")]
		[Cpp2IlInjected.Address(RVA = "0x555BC0", Offset = "0x554BC0", VA = "0x180555BC0")]
		get
		{
			return default(byte);
		}
		[Cpp2IlInjected.Token(Token = "0x6001DAC")]
		[Cpp2IlInjected.Address(RVA = "0x555BD0", Offset = "0x554BD0", VA = "0x180555BD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000287")]
	public TrackNode LastConnection
	{
		[Cpp2IlInjected.Token(Token = "0x6001DAE")]
		[Cpp2IlInjected.Address(RVA = "0x555D60", Offset = "0x554D60", VA = "0x180555D60")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000288")]
	public TrackNode FirstConnection
	{
		[Cpp2IlInjected.Token(Token = "0x6001DAF")]
		[Cpp2IlInjected.Address(RVA = "0x555DA0", Offset = "0x554DA0", VA = "0x180555DA0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000289")]
	public bool GameStarted
	{
		[Cpp2IlInjected.Token(Token = "0x6001DB0")]
		[Cpp2IlInjected.Address(RVA = "0x555DD0", Offset = "0x554DD0", VA = "0x180555DD0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001DAD")]
	[Cpp2IlInjected.Address(RVA = "0x555BE0", Offset = "0x554BE0", VA = "0x180555BE0")]
	public void ConnectTracks(TrackMover next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB1")]
	[Cpp2IlInjected.Address(RVA = "0x555DE0", Offset = "0x554DE0", VA = "0x180555DE0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB2")]
	[Cpp2IlInjected.Address(RVA = "0x555E80", Offset = "0x554E80", VA = "0x180555E80")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB3")]
	[Cpp2IlInjected.Address(RVA = "0x556130", Offset = "0x555130", VA = "0x180556130")]
	public TrackPool.Direction GetNextSpawnDirection()
	{
		return default(TrackPool.Direction);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB4")]
	[Cpp2IlInjected.Address(RVA = "0x5561B0", Offset = "0x5551B0", VA = "0x1805561B0")]
	public TrackPool.Direction GetNextSpawnDirection(TrackPool.Direction not)
	{
		return default(TrackPool.Direction);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB5")]
	[Cpp2IlInjected.Address(RVA = "0x556270", Offset = "0x555270", VA = "0x180556270", Slot = "12")]
	public override void OnSpawn()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB6")]
	[Cpp2IlInjected.Address(RVA = "0x556280", Offset = "0x555280", VA = "0x180556280")]
	public int RandomizeProps()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB7")]
	[Cpp2IlInjected.Address(RVA = "0x556330", Offset = "0x555330", VA = "0x180556330")]
	public void SetProps(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DB8")]
	[Cpp2IlInjected.Address(RVA = "0x5564E0", Offset = "0x5554E0", VA = "0x1805564E0")]
	public TrackMover()
	{
	}
}
