using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;

[Cpp2IlInjected.Token(Token = "0x2000211")]
public class TentacleSegmentManager : MonoBehaviour
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x2000212")]
	[CompilerGenerated]
	private struct _003CEnableSegmentManager_003Ed__10 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40009B2")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40009B3")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40009B4")]
		public TentacleSegmentManager _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40009B5")]
		private TaskAwaiter _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x6000AC2")]
		[Cpp2IlInjected.Address(RVA = "0x76E700", Offset = "0x76D700", VA = "0x18076E700", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000AC3")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40009AE")]
	private const int k_TentacleControllersPerAlloc = 10;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40009AF")]
	public List<TentacleController> m_TentacleControllers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40009B0")]
	private bool m_segmentMaangerAllowUpdates;

	[Cpp2IlInjected.FieldOffset(Offset = "0x21")]
	[Cpp2IlInjected.Token(Token = "0x40009B1")]
	private bool oddPass;

	[Cpp2IlInjected.Token(Token = "0x170000F1")]
	public static TentacleSegmentManager Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6000AB8")]
		[Cpp2IlInjected.Address(RVA = "0x76DF10", Offset = "0x76CF10", VA = "0x18076DF10")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000AB9")]
		[Cpp2IlInjected.Address(RVA = "0x76DF50", Offset = "0x76CF50", VA = "0x18076DF50")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABA")]
	[Cpp2IlInjected.Address(RVA = "0x76DF90", Offset = "0x76CF90", VA = "0x18076DF90")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABB")]
	[Cpp2IlInjected.Address(RVA = "0x76E140", Offset = "0x76D140", VA = "0x18076E140")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABC")]
	[Cpp2IlInjected.Address(RVA = "0x76E240", Offset = "0x76D240", VA = "0x18076E240")]
	private void GameStarted()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABD")]
	[Cpp2IlInjected.Address(RVA = "0x76E350", Offset = "0x76D350", VA = "0x18076E350")]
	[AsyncStateMachine(typeof(_003CEnableSegmentManager_003Ed__10))]
	private void EnableSegmentManager()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABE")]
	[Cpp2IlInjected.Address(RVA = "0x76E410", Offset = "0x76D410", VA = "0x18076E410")]
	private void FixedUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000ABF")]
	[Cpp2IlInjected.Address(RVA = "0x76E530", Offset = "0x76D530", VA = "0x18076E530")]
	public void AddTentacleController(TentacleController controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AC0")]
	[Cpp2IlInjected.Address(RVA = "0x76E5D0", Offset = "0x76D5D0", VA = "0x18076E5D0")]
	public void RemoveTentacleController(TentacleController controller)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000AC1")]
	[Cpp2IlInjected.Address(RVA = "0x76E630", Offset = "0x76D630", VA = "0x18076E630")]
	public TentacleSegmentManager()
	{
	}
}
