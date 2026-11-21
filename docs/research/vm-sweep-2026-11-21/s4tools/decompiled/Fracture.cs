using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using SuperGenius.Lib.Burst.Easing;
using SuperGenius.Lib.Burst.MeshModification;
using SuperGenius.Lib.Burst.Random;
using SuperGenius.Lib.Burst.Voronoi;
using SuperGenius.Scripts.Fracture.ScriptableObjects;
using Unity.Collections;
using Unity.Jobs;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.Networking;

[Cpp2IlInjected.Token(Token = "0x20002DC")]
[RequireComponent(typeof(NetworkIdentity))]
[RequireComponent(typeof(MeshFilter))]
public class Fracture : NetworkBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20002DD")]
	[CompilerGenerated]
	private sealed class _003CVoronoiSplitMeshJob_003Ed__25 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000FD3")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000FD4")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000FD5")]
		public Fracture _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000FD6")]
		public uint seed;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x4000FD7")]
		public float minRadius;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000FD8")]
		public float maxRadius;

		[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
		[Cpp2IlInjected.Token(Token = "0x4000FD9")]
		public int maxNewMeshes;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000FDA")]
		public EaseFuctions.EaseType easeType;

		[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
		[Cpp2IlInjected.Token(Token = "0x4000FDB")]
		private int _003CcutFaceMaterialIndex_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000FDC")]
		private List<Material> _003Cmaterials_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4000FDD")]
		private MeshData _003CmeshToCut_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
		[Cpp2IlInjected.Token(Token = "0x4000FDE")]
		private JobHandle _003Chandle_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
		[Cpp2IlInjected.Token(Token = "0x4000FDF")]
		private RandomPointsMinMaxRadiusJob _003CrandomPointsJob_003E5__6;

		[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
		[Cpp2IlInjected.Token(Token = "0x4000FE0")]
		private BruteVoronoiJob _003CvoronoiJob_003E5__7;

		[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
		[Cpp2IlInjected.Token(Token = "0x4000FE1")]
		private SplitMeshJob _003CsplitMeshJob_003E5__8;

		[Cpp2IlInjected.Token(Token = "0x17000139")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EEA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700013A")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EEC")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000EE7")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CVoronoiSplitMeshJob_003Ed__25(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EE8")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EE9")]
		[Cpp2IlInjected.Address(RVA = "0x3FE9A0", Offset = "0x3FD9A0", VA = "0x1803FE9A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000EEB")]
		[Cpp2IlInjected.Address(RVA = "0x3FFE90", Offset = "0x3FEE90", VA = "0x1803FFE90", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20002DE")]
	[CompilerGenerated]
	private sealed class _003CRaycastEdgeConnect_003Ed__26 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4000FE2")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4000FE3")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4000FE4")]
		public Fracture _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4000FE5")]
		private Rigidbody _003Crigidbody_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4000FE6")]
		private List<Collider> _003CattachedColliders_003E5__3;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4000FE7")]
		private bool[] _003CcollidersActiveState_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4000FE8")]
		private bool _003CrigidbodyKinimaticState_003E5__5;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4000FE9")]
		private List<SplitMeshContainer> _003CsplitMeshJointCast_003E5__6;

		[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
		[Cpp2IlInjected.Token(Token = "0x4000FEA")]
		private NativeArray<RaycastHit> _003CsphereRayResults_003E5__7;

		[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
		[Cpp2IlInjected.Token(Token = "0x4000FEB")]
		private NativeArray<SpherecastCommand> _003CsphereRayCommands_003E5__8;

		[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
		[Cpp2IlInjected.Token(Token = "0x4000FEC")]
		private JobHandle _003Chandle_003E5__9;

		[Cpp2IlInjected.Token(Token = "0x1700013B")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EF0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700013C")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6000EF2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6000EED")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CRaycastEdgeConnect_003Ed__26(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EEE")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000EEF")]
		[Cpp2IlInjected.Address(RVA = "0x3FFEE0", Offset = "0x3FEEE0", VA = "0x1803FFEE0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6000EF1")]
		[Cpp2IlInjected.Address(RVA = "0x401750", Offset = "0x400750", VA = "0x180401750", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000FC7")]
	public FractureSettingsScriptable FractureSettingsScriptable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4000FC8")]
	public FractureSettingsScriptable FractureLowSettingsScriptable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4000FC9")]
	public FractureSettingsData FractureSettingsData;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4000FCA")]
	public UnityEvent<bool> OnFracture;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4000FCB")]
	[SyncVar]
	private int _seed;

	[Cpp2IlInjected.FieldOffset(Offset = "0x54")]
	[Cpp2IlInjected.Token(Token = "0x4000FCC")]
	[SyncVar]
	private float _health;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4000FCD")]
	private Transform _fractorRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4000FCE")]
	private GameObject _fractureShardGameObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4000FCF")]
	public Rigidbody _targetRigidBodyConnection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4000FD0")]
	private List<SplitMeshContainer> _splitMeshes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4000FD1")]
	private bool _fractureCreated;

	[Cpp2IlInjected.Token(Token = "0x4000FD2")]
	private static int kRpcRpcEnableFracture;

	[Cpp2IlInjected.Token(Token = "0x17000137")]
	public int Network_seed
	{
		[Cpp2IlInjected.Token(Token = "0x6000EDD")]
		[Cpp2IlInjected.Address(RVA = "0x566F50", Offset = "0x565F50", VA = "0x180566F50")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x6000EDE")]
		[Cpp2IlInjected.Address(RVA = "0x7E1F40", Offset = "0x7E0F40", VA = "0x1807E1F40")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000138")]
	public float Network_health
	{
		[Cpp2IlInjected.Token(Token = "0x6000EDF")]
		[Cpp2IlInjected.Address(RVA = "0x467930", Offset = "0x466930", VA = "0x180467930")]
		get
		{
			return default(float);
		}
		[Cpp2IlInjected.Token(Token = "0x6000EE0")]
		[Cpp2IlInjected.Address(RVA = "0x7E1FA0", Offset = "0x7E0FA0", VA = "0x1807E1FA0")]
		[param: In]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC8")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EC9")]
	[Cpp2IlInjected.Address(RVA = "0x7DFF20", Offset = "0x7DEF20", VA = "0x1807DFF20", Slot = "12")]
	public override void OnStartServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECA")]
	[Cpp2IlInjected.Address(RVA = "0x7E0070", Offset = "0x7DF070", VA = "0x1807E0070", Slot = "13")]
	public override void OnStartClient()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECB")]
	[Cpp2IlInjected.Address(RVA = "0x7E00A0", Offset = "0x7DF0A0", VA = "0x1807E00A0")]
	protected void InitServer()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECC")]
	[Cpp2IlInjected.Address(RVA = "0x7E01F0", Offset = "0x7DF1F0", VA = "0x1807E01F0")]
	protected void GenerateSeed()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECD")]
	[Cpp2IlInjected.Address(RVA = "0x7E0290", Offset = "0x7DF290", VA = "0x1807E0290")]
	protected void InitHealth()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECE")]
	[Cpp2IlInjected.Address(RVA = "0x7E0330", Offset = "0x7DF330", VA = "0x1807E0330")]
	protected void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ECF")]
	[Cpp2IlInjected.Address(RVA = "0x7E0430", Offset = "0x7DF430", VA = "0x1807E0430")]
	protected void InitFracture(int seed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED0")]
	[Cpp2IlInjected.Address(RVA = "0x7E0520", Offset = "0x7DF520", VA = "0x1807E0520")]
	protected void SetupFractureShard()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED1")]
	[Cpp2IlInjected.Address(RVA = "0x7E0900", Offset = "0x7DF900", VA = "0x1807E0900")]
	protected void StartMeshSplit(uint seed)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED2")]
	[Cpp2IlInjected.Address(RVA = "0x7E09C0", Offset = "0x7DF9C0", VA = "0x1807E09C0")]
	protected void OnCollisionEnter(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED3")]
	[Cpp2IlInjected.Address(RVA = "0x7E0BF0", Offset = "0x7DFBF0", VA = "0x1807E0BF0")]
	protected void Damage(Collision collision)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED4")]
	[Cpp2IlInjected.Address(RVA = "0x7E0D90", Offset = "0x7DFD90", VA = "0x1807E0D90")]
	[ClientRpc]
	protected void RpcEnableFracture(Vector3 hitPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED5")]
	[Cpp2IlInjected.Address(RVA = "0x7E0E00", Offset = "0x7DFE00", VA = "0x1807E0E00")]
	protected void EnableFracture(Vector3 hitPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED6")]
	[Cpp2IlInjected.Address(RVA = "0x7E1720", Offset = "0x7E0720", VA = "0x1807E1720")]
	[IteratorStateMachine(typeof(_003CVoronoiSplitMeshJob_003Ed__25))]
	protected IEnumerator VoronoiSplitMeshJob(uint seed, float minRadius, float maxRadius, int maxNewMeshes, EaseFuctions.EaseType easeType = EaseFuctions.EaseType.None)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED7")]
	[Cpp2IlInjected.Address(RVA = "0x7E17B0", Offset = "0x7E07B0", VA = "0x1807E17B0")]
	[IteratorStateMachine(typeof(_003CRaycastEdgeConnect_003Ed__26))]
	private IEnumerator RaycastEdgeConnect()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED8")]
	[Cpp2IlInjected.Address(RVA = "0x7E1800", Offset = "0x7E0800", VA = "0x1807E1800")]
	private void GlueEdges()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ED9")]
	[Cpp2IlInjected.Address(RVA = "0x7E18E0", Offset = "0x7E08E0", VA = "0x1807E18E0")]
	private void AddColliders()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EDA")]
	[Cpp2IlInjected.Address(RVA = "0x7E1AB0", Offset = "0x7E0AB0", VA = "0x1807E1AB0")]
	protected void AddJoints()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EDB")]
	[Cpp2IlInjected.Address(RVA = "0x7E1E70", Offset = "0x7E0E70", VA = "0x1807E1E70")]
	public Fracture()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EDC")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void UNetVersion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE1")]
	[Cpp2IlInjected.Address(RVA = "0x7E2000", Offset = "0x7E1000", VA = "0x1807E2000")]
	protected static void InvokeRpcRpcEnableFracture(NetworkBehaviour obj, NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE2")]
	[Cpp2IlInjected.Address(RVA = "0x7E21E0", Offset = "0x7E11E0", VA = "0x1807E21E0")]
	public void CallRpcEnableFracture(Vector3 hitPoint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE3")]
	[Cpp2IlInjected.Address(RVA = "0x7E2450", Offset = "0x7E1450", VA = "0x1807E2450")]
	static Fracture()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE4")]
	[Cpp2IlInjected.Address(RVA = "0x7E2590", Offset = "0x7E1590", VA = "0x1807E2590", Slot = "8")]
	public override bool OnSerialize(NetworkWriter writer, bool forceAll)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE5")]
	[Cpp2IlInjected.Address(RVA = "0x7E26A0", Offset = "0x7E16A0", VA = "0x1807E26A0", Slot = "9")]
	public override void OnDeserialize(NetworkReader reader, bool initialState)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000EE6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "10")]
	public override void PreStartClient()
	{
	}
}
