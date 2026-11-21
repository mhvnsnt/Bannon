using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.UI.Utils;
using UnityEngine;
using UnityEngine.ResourceManagement.AsyncOperations;

namespace GB.Data.Loading;

[Cpp2IlInjected.Token(Token = "0x20006AE")]
public class AssetsDownloader : ScriptableObject
{
	[Cpp2IlInjected.Token(Token = "0x20006AF")]
	[CompilerGenerated]
	private sealed class _003C_003Ec__DisplayClass16_0
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002230")]
		public bool needToReload;

		[Cpp2IlInjected.Token(Token = "0x6002832")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public _003C_003Ec__DisplayClass16_0()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002833")]
		[Cpp2IlInjected.Address(RVA = "0x617640", Offset = "0x616640", VA = "0x180617640")]
		internal void _003CDownload_003Eb__0()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20006B0")]
	[CompilerGenerated]
	private sealed class _003CDownload_003Ed__16 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002231")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002232")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002233")]
		public AssetsDownloader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002234")]
		public int endStep;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x4002235")]
		public int startStep;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4002236")]
		private _003C_003Ec__DisplayClass16_0 _003C_003E8__1;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4002237")]
		private int _003CtotalStep_003E5__2;

		[Cpp2IlInjected.Token(Token = "0x17000405")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002837")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000406")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6002839")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002834")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CDownload_003Ed__16(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002835")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002836")]
		[Cpp2IlInjected.Address(RVA = "0x617650", Offset = "0x616650", VA = "0x180617650", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6002838")]
		[Cpp2IlInjected.Address(RVA = "0x617940", Offset = "0x616940", VA = "0x180617940", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20006B1")]
	[CompilerGenerated]
	private sealed class _003CStartDownload_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002238")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002239")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400223A")]
		public AssetsDownloader _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400223B")]
		public int startStep;

		[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
		[Cpp2IlInjected.Token(Token = "0x400223C")]
		public int totalStep;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400223D")]
		private AsyncOperationHandle _003CdownloadHandle_003E5__2;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x400223E")]
		private float _003Cprogress_003E5__3;

		[Cpp2IlInjected.Token(Token = "0x17000407")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600283D")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000408")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x600283F")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600283A")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CStartDownload_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600283B")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600283C")]
		[Cpp2IlInjected.Address(RVA = "0x617990", Offset = "0x616990", VA = "0x180617990", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x600283E")]
		[Cpp2IlInjected.Address(RVA = "0x617CA0", Offset = "0x616CA0", VA = "0x180617CA0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400222D")]
	public readonly IList Assets;

	[Cpp2IlInjected.Token(Token = "0x17000401")]
	public LoadingBar LoadingBar
	{
		[Cpp2IlInjected.Token(Token = "0x6002827")]
		[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002828")]
		[Cpp2IlInjected.Address(RVA = "0x3C7170", Offset = "0x3C6170", VA = "0x1803C7170")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000402")]
	private bool IsDownloading
	{
		[Cpp2IlInjected.Token(Token = "0x6002829")]
		[Cpp2IlInjected.Address(RVA = "0x3E68F0", Offset = "0x3E58F0", VA = "0x1803E68F0")]
		[CompilerGenerated]
		get
		{
			return default(bool);
		}
		[Cpp2IlInjected.Token(Token = "0x600282A")]
		[Cpp2IlInjected.Address(RVA = "0x4A3A80", Offset = "0x4A2A80", VA = "0x1804A3A80")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000403")]
	private AsyncOperationStatus DownloadingStatus
	{
		[Cpp2IlInjected.Token(Token = "0x600282B")]
		[Cpp2IlInjected.Address(RVA = "0x594620", Offset = "0x593620", VA = "0x180594620")]
		[CompilerGenerated]
		get
		{
			return default(AsyncOperationStatus);
		}
		[Cpp2IlInjected.Token(Token = "0x600282C")]
		[Cpp2IlInjected.Address(RVA = "0x617450", Offset = "0x616450", VA = "0x180617450")]
		[CompilerGenerated]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000404")]
	private bool IsDownloadSuccessfully
	{
		[Cpp2IlInjected.Token(Token = "0x600282D")]
		[Cpp2IlInjected.Address(RVA = "0x617460", Offset = "0x616460", VA = "0x180617460")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600282E")]
	[Cpp2IlInjected.Address(RVA = "0x617480", Offset = "0x616480", VA = "0x180617480")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600282F")]
	[Cpp2IlInjected.Address(RVA = "0x6174E0", Offset = "0x6164E0", VA = "0x1806174E0")]
	[IteratorStateMachine(typeof(_003CDownload_003Ed__16))]
	public IEnumerator Download(int startStep, int endStep)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002830")]
	[Cpp2IlInjected.Address(RVA = "0x617550", Offset = "0x616550", VA = "0x180617550")]
	[IteratorStateMachine(typeof(_003CStartDownload_003Ed__17))]
	private IEnumerator StartDownload(int startStep, int totalStep)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6002831")]
	[Cpp2IlInjected.Address(RVA = "0x6175C0", Offset = "0x6165C0", VA = "0x1806175C0")]
	public AssetsDownloader()
	{
	}
}
