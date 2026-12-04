using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using TMPro;
using UnityEngine;

namespace GB.Utils;

[Cpp2IlInjected.Token(Token = "0x20007E4")]
public class PeripheralHandler : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20007E5")]
	private enum PeripheralFailState
	{
		[Cpp2IlInjected.Token(Token = "0x4002820")]
		None,
		[Cpp2IlInjected.Token(Token = "0x4002821")]
		Fading,
		[Cpp2IlInjected.Token(Token = "0x4002822")]
		Shown,
		[Cpp2IlInjected.Token(Token = "0x4002823")]
		Sleep
	}

	[Cpp2IlInjected.Token(Token = "0x20007E6")]
	[CompilerGenerated]
	private sealed class _003CHackSleep_003Ed__24 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002824")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002825")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002826")]
		public PeripheralHandler _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170004E9")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003075")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004EA")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6003077")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6003072")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CHackSleep_003Ed__24(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003073")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6003074")]
		[Cpp2IlInjected.Address(RVA = "0x6DC2A0", Offset = "0x6DB2A0", VA = "0x1806DC2A0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6003076")]
		[Cpp2IlInjected.Address(RVA = "0x6DC330", Offset = "0x6DB330", VA = "0x1806DC330", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002810")]
	private PeripheralFailState currentState;

	[Cpp2IlInjected.Token(Token = "0x4002811")]
	private static PeripheralHandler _instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002812")]
	[SerializeField]
	private LayerMask AlertUIMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002813")]
	[SerializeField]
	private Color AlertBackgroundColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002814")]
	[SerializeField]
	private CameraClearFlags AlertClearFlags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x4002815")]
	private LayerMask _previousMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002816")]
	private Color _previousBackColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002817")]
	private CameraClearFlags _previousClearFlags;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002818")]
	[SerializeField]
	private TextMeshProUGUI AlertUIRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002819")]
	[SerializeField]
	private Canvas _uiRoot;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400281A")]
	[SerializeField]
	private Camera _uiCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x400281B")]
	private GameObject _previousSelectable;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400281C")]
	private string _reason;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x400281D")]
	private PeripheralFail _alertType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x400281E")]
	[SerializeField]
	private PeripheralMonitoring _monitor;

	[Cpp2IlInjected.Token(Token = "0x170004E7")]
	public static PeripheralHandler Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6003062")]
		[Cpp2IlInjected.Address(RVA = "0x6D8F40", Offset = "0x6D7F40", VA = "0x1806D8F40")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6003063")]
		[Cpp2IlInjected.Address(RVA = "0x6D9090", Offset = "0x6D8090", VA = "0x1806D9090")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x170004E8")]
	public bool AlertActive
	{
		[Cpp2IlInjected.Token(Token = "0x6003064")]
		[Cpp2IlInjected.Address(RVA = "0x6D90D0", Offset = "0x6D80D0", VA = "0x1806D90D0")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6003061")]
	[Cpp2IlInjected.Address(RVA = "0x6D8F00", Offset = "0x6D7F00", VA = "0x1806D8F00")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003065")]
	[Cpp2IlInjected.Address(RVA = "0x6D90E0", Offset = "0x6D80E0", VA = "0x1806D90E0")]
	public bool IsUserPresent()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6003066")]
	[Cpp2IlInjected.Address(RVA = "0x6D9110", Offset = "0x6D8110", VA = "0x1806D9110")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003067")]
	[Cpp2IlInjected.Address(RVA = "0x6D93C0", Offset = "0x6D83C0", VA = "0x1806D93C0")]
	[IteratorStateMachine(typeof(_003CHackSleep_003Ed__24))]
	private IEnumerator HackSleep()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6003068")]
	[Cpp2IlInjected.Address(RVA = "0x6D9410", Offset = "0x6D8410", VA = "0x1806D9410")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6003069")]
	[Cpp2IlInjected.Address(RVA = "0x6DA310", Offset = "0x6D9310", VA = "0x1806DA310")]
	private void StartAlert(string message)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600306A")]
	[Cpp2IlInjected.Address(RVA = "0x6DA9F0", Offset = "0x6D99F0", VA = "0x1806DA9F0")]
	private void FlipToAlert()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600306B")]
	[Cpp2IlInjected.Address(RVA = "0x6DB810", Offset = "0x6DA810", VA = "0x1806DB810")]
	private void FlipFromAlert(bool forceImmediate = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600306C")]
	[Cpp2IlInjected.Address(RVA = "0x6DBD40", Offset = "0x6DAD40", VA = "0x1806DBD40")]
	private void AlertEnded()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600306D")]
	[Cpp2IlInjected.Address(RVA = "0x6DBF00", Offset = "0x6DAF00", VA = "0x1806DBF00")]
	private void UpdateActiveCamera(Camera newCamera)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600306E")]
	[Cpp2IlInjected.Address(RVA = "0x6DC1F0", Offset = "0x6DB1F0", VA = "0x1806DC1F0")]
	public PeripheralHandler()
	{
	}
}
