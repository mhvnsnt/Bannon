using System.Collections.Generic;
using CoreNet.Pooling;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

namespace GB.Stages.Train;

[Cpp2IlInjected.Token(Token = "0x2000534")]
public class TrackPool : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000535")]
	private struct SpawnQueue
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001B0A")]
		public Direction direction;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x4001B0B")]
		public int props;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x4001B0C")]
		public byte tag;

		[Cpp2IlInjected.Token(Token = "0x6001DDB")]
		[Cpp2IlInjected.Address(RVA = "0x55A1E0", Offset = "0x5591E0", VA = "0x18055A1E0")]
		public SpawnQueue(Direction dir, int props, byte tag)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000536")]
	public enum Type
	{
		[Cpp2IlInjected.Token(Token = "0x4001B0E")]
		cliffside
	}

	[Cpp2IlInjected.Token(Token = "0x2000537")]
	public enum Direction
	{
		[Cpp2IlInjected.Token(Token = "0x4001B10")]
		Straight,
		[Cpp2IlInjected.Token(Token = "0x4001B11")]
		Left,
		[Cpp2IlInjected.Token(Token = "0x4001B12")]
		Right,
		[Cpp2IlInjected.Token(Token = "0x4001B13")]
		EscalationStart,
		[Cpp2IlInjected.Token(Token = "0x4001B14")]
		EscalationEnd
	}

	[Cpp2IlInjected.Token(Token = "0x2000538")]
	public enum Escalation
	{
		[Cpp2IlInjected.Token(Token = "0x4001B16")]
		landSlide
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001AE9")]
	public int activeTrackPieces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4001AEA")]
	public float trackMovementSpeed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001AEB")]
	public float maxWonderArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x4001AEC")]
	public float forceReturnArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001AED")]
	[Space]
	[Header("Pools")]
	public Pool trackPoolStright;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001AEE")]
	public Pool trackPoolLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001AEF")]
	public Pool trackPoolRight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001AF0")]
	public Pool trackEscalationStart;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001AF1")]
	public Pool trackEscalationEnd;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001AF2")]
	[Space]
	[Header("Landslide Escalation")]
	public float maxLandslideBoulderScale;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001AF3")]
	public Transform[] landSlideBoulderSpawns;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001AF4")]
	[SerializeField]
	public Pool[] boulderPool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001AF5")]
	[Header("Escalation Timing")]
	public Vector2 startEscalationRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001AF6")]
	public Vector2 escalationDurationRange;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001AF7")]
	private float startEscalation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001AF8")]
	private float endEscalation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001AF9")]
	[HideInInspector]
	public int trackQueue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x9C")]
	[Cpp2IlInjected.Token(Token = "0x4001AFA")]
	private bool _gameStarted;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001AFB")]
	private TrackMover _lastTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001AFC")]
	[Header("Debug")]
	public Direction nextTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xAC")]
	[Cpp2IlInjected.Token(Token = "0x4001AFD")]
	private Vector3 offsetStraight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001AFE")]
	private Vector3 offsetLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC4")]
	[Cpp2IlInjected.Token(Token = "0x4001AFF")]
	private Vector3 offsetRight;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001B00")]
	private Escalation escalation;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD4")]
	[Cpp2IlInjected.Token(Token = "0x4001B01")]
	private float escalationTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001B02")]
	private bool startEscalationTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD9")]
	[Cpp2IlInjected.Token(Token = "0x4001B03")]
	private bool endEscalationTriggered;

	[Cpp2IlInjected.FieldOffset(Offset = "0xDC")]
	[Cpp2IlInjected.Token(Token = "0x4001B04")]
	private Vector3 trackEndPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001B05")]
	private Queue<SpawnQueue> _clientSpawnQueue;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001B06")]
	[HideInInspector]
	public List<TrackMover> activeTrack;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001B07")]
	private byte _trackTag;

	[Cpp2IlInjected.Token(Token = "0x4001B08")]
	private static int kRpcRpc_SpawnTrack;

	[Cpp2IlInjected.Token(Token = "0x4001B09")]
	private static int kRpcRpc_SetProps;

	[Cpp2IlInjected.Token(Token = "0x1700028D")]
	public TrackMover LastTrack
	{
		[Cpp2IlInjected.Token(Token = "0x6001DBE")]
		[Cpp2IlInjected.Address(RVA = "0x4DF1F0", Offset = "0x4DE1F0", VA = "0x1804DF1F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700028E")]
	public Vector3 NextSpawnPoint
	{
		[Cpp2IlInjected.Token(Token = "0x6001DBF")]
		[Cpp2IlInjected.Address(RVA = "0x556730", Offset = "0x555730", VA = "0x180556730")]
		get
		{
			return default(Vector3);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC0")]
	[Cpp2IlInjected.Address(RVA = "0x556880", Offset = "0x555880", VA = "0x180556880")]
	public TrackMover GetTrack(byte syncTag)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC1")]
	[Cpp2IlInjected.Address(RVA = "0x556940", Offset = "0x555940", VA = "0x180556940")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC2")]
	[Cpp2IlInjected.Address(RVA = "0x556E80", Offset = "0x555E80", VA = "0x180556E80")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC3")]
	[Cpp2IlInjected.Address(RVA = "0x557040", Offset = "0x556040", VA = "0x180557040")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC4")]
	[Cpp2IlInjected.Address(RVA = "0x557200", Offset = "0x556200", VA = "0x180557200")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC5")]
	[Cpp2IlInjected.Address(RVA = "0x5575F0", Offset = "0x5565F0", VA = "0x1805575F0")]
	[ContextMenu("Force Escalation Start")]
	private void StartEscalation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC6")]
	[Cpp2IlInjected.Address(RVA = "0x557610", Offset = "0x556610", VA = "0x180557610")]
	[ContextMenu("Force Escalation End")]
	private void EndEscalation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC7")]
	[Cpp2IlInjected.Address(RVA = "0x557630", Offset = "0x556630", VA = "0x180557630")]
	[ContextMenu("Force Rock Spawn")]
	private void SpawnRock()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC8")]
	[Cpp2IlInjected.Address(RVA = "0x557A50", Offset = "0x556A50", VA = "0x180557A50")]
	[Server]
	[ContextMenu("Force Track Spawn")]
	public void SpawnTrack()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DC9")]
	[Cpp2IlInjected.Address(RVA = "0x557B40", Offset = "0x556B40", VA = "0x180557B40")]
	public bool SpawnTrack(Pool pool)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCA")]
	[Cpp2IlInjected.Address(RVA = "0x557CB0", Offset = "0x556CB0", VA = "0x180557CB0")]
	public void SpawnTrack(TrackMover track)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCB")]
	[Cpp2IlInjected.Address(RVA = "0x558730", Offset = "0x557730", VA = "0x180558730")]
	private void _lastTrack_OnRepool(IPooledItem item)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCC")]
	[Cpp2IlInjected.Address(RVA = "0x558930", Offset = "0x557930", VA = "0x180558930")]
	[Server]
	private void SpawnTrack(Direction nextDirection)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCD")]
	[Cpp2IlInjected.Address(RVA = "0x558AD0", Offset = "0x557AD0", VA = "0x180558AD0")]
	[ClientRpc]
	private void Rpc_SpawnTrack(Direction nextDirection, int props, byte tag)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCE")]
	[Cpp2IlInjected.Address(RVA = "0x558C50", Offset = "0x557C50", VA = "0x180558C50")]
	private bool SpawnTrackLogic(Direction nextDirection)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DCF")]
	[Cpp2IlInjected.Address(RVA = "0x558EA0", Offset = "0x557EA0", VA = "0x180558EA0")]
	[Server]
	private bool FallbackSpawn(Direction fallbackTo)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD0")]
	[Cpp2IlInjected.Address(RVA = "0x559250", Offset = "0x558250", VA = "0x180559250")]
	[ClientRpc]
	private void Rpc_SetProps(int tag, int props)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD1")]
	[Cpp2IlInjected.Address(RVA = "0x5593A0", Offset = "0x5583A0", VA = "0x1805593A0")]
	public TrackPool()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD3")]
	[Cpp2IlInjected.Address(RVA = "0x559570", Offset = "0x558570", VA = "0x180559570")]
	protected static void InvokeRpcRpc_SpawnTrack(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD4")]
	[Cpp2IlInjected.Address(RVA = "0x559830", Offset = "0x558830", VA = "0x180559830")]
	protected static void InvokeRpcRpc_SetProps(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD5")]
	[Cpp2IlInjected.Address(RVA = "0x559AD0", Offset = "0x558AD0", VA = "0x180559AD0")]
	public void CallRpc_SpawnTrack(Direction nextDirection, int props, byte tag)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD6")]
	[Cpp2IlInjected.Address(RVA = "0x559D60", Offset = "0x558D60", VA = "0x180559D60")]
	public void CallRpc_SetProps(int tag, int props)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD7")]
	[Cpp2IlInjected.Address(RVA = "0x559FC0", Offset = "0x558FC0", VA = "0x180559FC0")]
	static TrackPool()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD8")]
	[Cpp2IlInjected.Address(RVA = "0x4672A0", Offset = "0x4662A0", VA = "0x1804672A0", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6001DD9")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001DDA")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
