using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Platform.Utils;

[Cpp2IlInjected.Token(Token = "0x2000552")]
public class AutoSaveLogo : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000553")]
	[CompilerGenerated]
	private sealed class _003CWaitToCloseLocalSaving_003Ed__17 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BB0")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001BB1")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001BB2")]
		public AutoSaveLogo _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170002A2")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001ECE")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002A3")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001ED0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001ECB")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitToCloseLocalSaving_003Ed__17(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ECC")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ECD")]
		[Cpp2IlInjected.Address(RVA = "0x56BF60", Offset = "0x56AF60", VA = "0x18056BF60", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001ECF")]
		[Cpp2IlInjected.Address(RVA = "0x56C060", Offset = "0x56B060", VA = "0x18056C060", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000554")]
	[CompilerGenerated]
	private sealed class _003CWaitToCloseLocalLoading_003Ed__20 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BB3")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001BB4")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001BB5")]
		public AutoSaveLogo _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170002A4")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001ED4")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002A5")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001ED6")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED1")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitToCloseLocalLoading_003Ed__20(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED2")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED3")]
		[Cpp2IlInjected.Address(RVA = "0x56C0B0", Offset = "0x56B0B0", VA = "0x18056C0B0", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED5")]
		[Cpp2IlInjected.Address(RVA = "0x56C1B0", Offset = "0x56B1B0", VA = "0x18056C1B0", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000555")]
	[CompilerGenerated]
	private sealed class _003CWaitToCloseCloudSaving_003Ed__23 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BB6")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001BB7")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001BB8")]
		public AutoSaveLogo _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170002A6")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EDA")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002A7")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EDC")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED7")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitToCloseCloudSaving_003Ed__23(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED8")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001ED9")]
		[Cpp2IlInjected.Address(RVA = "0x56C200", Offset = "0x56B200", VA = "0x18056C200", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001EDB")]
		[Cpp2IlInjected.Address(RVA = "0x56C300", Offset = "0x56B300", VA = "0x18056C300", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x2000556")]
	[CompilerGenerated]
	private sealed class _003CWaitToCloseCloudLoading_003Ed__26 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001BB9")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001BBA")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001BBB")]
		public AutoSaveLogo _003C_003E4__this;

		[Cpp2IlInjected.Token(Token = "0x170002A8")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EE0")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170002A9")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001EE2")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001EDD")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CWaitToCloseCloudLoading_003Ed__26(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001EDE")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001EDF")]
		[Cpp2IlInjected.Address(RVA = "0x56C350", Offset = "0x56B350", VA = "0x18056C350", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001EE1")]
		[Cpp2IlInjected.Address(RVA = "0x56C450", Offset = "0x56B450", VA = "0x18056C450", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001BA4")]
	[SerializeField]
	private GameObject _SaveLocalObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001BA5")]
	[SerializeField]
	private Transform _SaveLocalObjectTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001BA6")]
	[SerializeField]
	private GameObject _LoadLocalObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001BA7")]
	[SerializeField]
	private Transform _LoadLocalObjectTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001BA8")]
	[SerializeField]
	private GameObject _SaveCloudObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001BA9")]
	[SerializeField]
	private Transform _SaveCloudObjectTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001BAA")]
	[SerializeField]
	private GameObject _LoadCloudObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001BAB")]
	[SerializeField]
	private Transform _LoadCloudObjectTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001BAC")]
	private bool _localSaving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x59")]
	[Cpp2IlInjected.Token(Token = "0x4001BAD")]
	private bool _localLoading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5A")]
	[Cpp2IlInjected.Token(Token = "0x4001BAE")]
	private bool _CloudSaving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x5B")]
	[Cpp2IlInjected.Token(Token = "0x4001BAF")]
	private bool _CloudLoading;

	[Cpp2IlInjected.Token(Token = "0x6001EBB")]
	[Cpp2IlInjected.Address(RVA = "0x56ACD0", Offset = "0x569CD0", VA = "0x18056ACD0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EBC")]
	[Cpp2IlInjected.Address(RVA = "0x56B3A0", Offset = "0x56A3A0", VA = "0x18056B3A0")]
	private void OnSaveLoadFailEvent(bool save)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EBD")]
	[Cpp2IlInjected.Address(RVA = "0x56B430", Offset = "0x56A430", VA = "0x18056B430")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EBE")]
	[Cpp2IlInjected.Address(RVA = "0x56B8A0", Offset = "0x56A8A0", VA = "0x18056B8A0")]
	private void StartSaveLocal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EBF")]
	[Cpp2IlInjected.Address(RVA = "0x56B9A0", Offset = "0x56A9A0", VA = "0x18056B9A0")]
	private void StopSaveLocal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC0")]
	[Cpp2IlInjected.Address(RVA = "0x56BA00", Offset = "0x56AA00", VA = "0x18056BA00")]
	[IteratorStateMachine(typeof(_003CWaitToCloseLocalSaving_003Ed__17))]
	private IEnumerator WaitToCloseLocalSaving()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC1")]
	[Cpp2IlInjected.Address(RVA = "0x56BA50", Offset = "0x56AA50", VA = "0x18056BA50")]
	private void StartLoadLocal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC2")]
	[Cpp2IlInjected.Address(RVA = "0x56BB50", Offset = "0x56AB50", VA = "0x18056BB50")]
	private void StopLoadLocal()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC3")]
	[Cpp2IlInjected.Address(RVA = "0x56BBB0", Offset = "0x56ABB0", VA = "0x18056BBB0")]
	[IteratorStateMachine(typeof(_003CWaitToCloseLocalLoading_003Ed__20))]
	private IEnumerator WaitToCloseLocalLoading()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC4")]
	[Cpp2IlInjected.Address(RVA = "0x56BC00", Offset = "0x56AC00", VA = "0x18056BC00")]
	private void StartSaveCloud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC5")]
	[Cpp2IlInjected.Address(RVA = "0x56BD00", Offset = "0x56AD00", VA = "0x18056BD00")]
	private void StopSaveCloud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC6")]
	[Cpp2IlInjected.Address(RVA = "0x56BD60", Offset = "0x56AD60", VA = "0x18056BD60")]
	[IteratorStateMachine(typeof(_003CWaitToCloseCloudSaving_003Ed__23))]
	private IEnumerator WaitToCloseCloudSaving()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC7")]
	[Cpp2IlInjected.Address(RVA = "0x56BDB0", Offset = "0x56ADB0", VA = "0x18056BDB0")]
	private void StartLoadCloud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC8")]
	[Cpp2IlInjected.Address(RVA = "0x56BEB0", Offset = "0x56AEB0", VA = "0x18056BEB0")]
	private void StopLoadCloud()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001EC9")]
	[Cpp2IlInjected.Address(RVA = "0x56BF10", Offset = "0x56AF10", VA = "0x18056BF10")]
	[IteratorStateMachine(typeof(_003CWaitToCloseCloudLoading_003Ed__26))]
	private IEnumerator WaitToCloseCloudLoading()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001ECA")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public AutoSaveLogo()
	{
	}
}
