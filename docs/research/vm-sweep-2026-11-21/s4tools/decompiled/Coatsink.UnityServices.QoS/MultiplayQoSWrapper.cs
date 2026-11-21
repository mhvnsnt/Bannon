using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using System.Threading.Tasks;
using Cpp2IlInjected;
using Unity.Services.Matchmaker.Models;
using Unity.Services.Qos;

namespace Coatsink.UnityServices.QoS;

[Cpp2IlInjected.Token(Token = "0x200043A")]
public class MultiplayQoSWrapper
{
	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x200043B")]
	[CompilerGenerated]
	private struct _003CStartQosDiscoveryAsync_003Ed__17 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016DA")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016DB")]
		public AsyncVoidMethodBuilder _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016DC")]
		public MultiplayQoSWrapper _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016DD")]
		private TaskAwaiter<QosResult[]> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017AB")]
		[Cpp2IlInjected.Address(RVA = "0x4BA750", Offset = "0x4B9750", VA = "0x1804BA750", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017AC")]
		[Cpp2IlInjected.Address(RVA = "0x4B97D0", Offset = "0x4B87D0", VA = "0x1804B97D0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[StructLayout(3)]
	[Cpp2IlInjected.Token(Token = "0x200043D")]
	[CompilerGenerated]
	private struct _003CStartQosDiscoveryInternal_003Ed__18 : IAsyncStateMachine
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40016E3")]
		public int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40016E4")]
		public AsyncTaskMethodBuilder<QosResult[]> _003C_003Et__builder;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x40016E5")]
		public MultiplayQoSWrapper _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x40016E6")]
		private List<QosResult> _003ClistQoSResults_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x40016E7")]
		private Dictionary<string, List<string>>.Enumerator _003C_003E7__wrap2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
		[Cpp2IlInjected.Token(Token = "0x40016E8")]
		private KeyValuePair<string, List<string>> _003CqosRegionsByMpRegion_003E5__4;

		[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
		[Cpp2IlInjected.Token(Token = "0x40016E9")]
		private TaskAwaiter<IList<IQosResult>> _003C_003Eu__1;

		[Cpp2IlInjected.Token(Token = "0x60017B3")]
		[Cpp2IlInjected.Address(RVA = "0x4BAFF0", Offset = "0x4B9FF0", VA = "0x1804BAFF0", Slot = "4")]
		private void MoveNext()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60017B4")]
		[Cpp2IlInjected.Address(RVA = "0x4BC4F0", Offset = "0x4BB4F0", VA = "0x1804BC4F0", Slot = "5")]
		[DebuggerHidden]
		private void SetStateMachine(IAsyncStateMachine stateMachine)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x40016D3")]
	public const float QosResultFrequencySeconds = 300f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40016D5")]
	private float qosTimer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40016D6")]
	private object _locker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40016D7")]
	private bool _updating;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40016D8")]
	private Action _waitingAction;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40016D9")]
	private QosResult[] _results;

	[Cpp2IlInjected.Token(Token = "0x170001FB")]
	public QosResult[] QosResults
	{
		[Cpp2IlInjected.Token(Token = "0x60017A1")]
		[Cpp2IlInjected.Address(RVA = "0x4B9D80", Offset = "0x4B8D80", VA = "0x1804B9D80")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170001FC")]
	public string FleetId
	{
		[Cpp2IlInjected.Token(Token = "0x60017A2")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60017A3")]
		[Cpp2IlInjected.Address(RVA = "0x385220", Offset = "0x384220", VA = "0x180385220")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60017A4")]
	[Cpp2IlInjected.Address(RVA = "0x4B9EE0", Offset = "0x4B8EE0", VA = "0x1804B9EE0")]
	public void ForceUpdate(Action onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017A5")]
	[Cpp2IlInjected.Address(RVA = "0x4BA0D0", Offset = "0x4B90D0", VA = "0x1804BA0D0")]
	public void ForgetWaiting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017A6")]
	[Cpp2IlInjected.Address(RVA = "0x4BA230", Offset = "0x4B9230", VA = "0x1804BA230")]
	public MultiplayQoSWrapper(string fleetId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017A7")]
	[Cpp2IlInjected.Address(RVA = "0x4BA290", Offset = "0x4B9290", VA = "0x1804BA290")]
	public void Update(float dt)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017A8")]
	[Cpp2IlInjected.Address(RVA = "0x4BA2B0", Offset = "0x4B92B0", VA = "0x1804BA2B0")]
	private void RunUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017A9")]
	[Cpp2IlInjected.Address(RVA = "0x4BA5A0", Offset = "0x4B95A0", VA = "0x1804BA5A0")]
	[AsyncStateMachine(typeof(_003CStartQosDiscoveryAsync_003Ed__17))]
	private void StartQosDiscoveryAsync()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60017AA")]
	[Cpp2IlInjected.Address(RVA = "0x4BA660", Offset = "0x4B9660", VA = "0x1804BA660")]
	[AsyncStateMachine(typeof(_003CStartQosDiscoveryInternal_003Ed__18))]
	private Task<QosResult[]> StartQosDiscoveryInternal()
	{
		return null;
	}
}
