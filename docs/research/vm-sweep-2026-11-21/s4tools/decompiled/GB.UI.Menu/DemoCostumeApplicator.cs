using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using GB.Platform.Lobby;
using TMPro;
using UnityEngine;
using UnityEngine.Events;
using UnityEngine.UI;

namespace GB.UI.Menu;

[Cpp2IlInjected.Token(Token = "0x2000720")]
public class DemoCostumeApplicator : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000721")]
	private class ButtonCarrier
	{
		[Cpp2IlInjected.Token(Token = "0x2000722")]
		[CompilerGenerated]
		private sealed class _003CPulse_003Ed__9 : IEnumerator<object>, IEnumerator, IDisposable
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x400246F")]
			private int _003C_003E1__state;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x4002470")]
			private object _003C_003E2__current;

			[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
			[Cpp2IlInjected.Token(Token = "0x4002471")]
			public float time;

			[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
			[Cpp2IlInjected.Token(Token = "0x4002472")]
			public ButtonCarrier _003C_003E4__this;

			[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
			[Cpp2IlInjected.Token(Token = "0x4002473")]
			private float _003Cremaining_003E5__2;

			[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
			[Cpp2IlInjected.Token(Token = "0x4002474")]
			private ColorBlock _003Ccolours_003E5__3;

			[Cpp2IlInjected.Token(Token = "0x17000475")]
			object IEnumerator<object>.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6002B8F")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x17000476")]
			object IEnumerator.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6002B91")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x6002B8C")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[DebuggerHidden]
			public _003CPulse_003Ed__9(int _003C_003E1__state)
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6002B8D")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
			[DebuggerHidden]
			void IDisposable.Dispose()
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6002B8E")]
			[Cpp2IlInjected.Address(RVA = "0x658000", Offset = "0x657000", VA = "0x180658000", Slot = "6")]
			private bool MoveNext()
			{
				return default(bool);
			}

			[Cpp2IlInjected.Token(Token = "0x6002B90")]
			[Cpp2IlInjected.Address(RVA = "0x658320", Offset = "0x657320", VA = "0x180658320", Slot = "8")]
			[DebuggerHidden]
			void IEnumerator.Reset()
			{
			}
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400246B")]
		public GameObject obj;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400246C")]
		public Button button;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400246D")]
		private Coroutine pulse;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400246E")]
		private Color colourTarget;

		[Cpp2IlInjected.Token(Token = "0x17000474")]
		public bool IsPulsing
		{
			[Cpp2IlInjected.Token(Token = "0x6002B89")]
			[Cpp2IlInjected.Address(RVA = "0x60FB00", Offset = "0x60EB00", VA = "0x18060FB00")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002B86")]
		[Cpp2IlInjected.Address(RVA = "0x657C70", Offset = "0x656C70", VA = "0x180657C70")]
		public ButtonCarrier(GameObject obj, Button button)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002B87")]
		[Cpp2IlInjected.Address(RVA = "0x657C90", Offset = "0x656C90", VA = "0x180657C90")]
		public void StartPulse(MonoBehaviour obj, float time)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002B88")]
		[Cpp2IlInjected.Address(RVA = "0x657D20", Offset = "0x656D20", VA = "0x180657D20")]
		public void ClearPulse(MonoBehaviour obj)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002B8A")]
		[Cpp2IlInjected.Address(RVA = "0x657E80", Offset = "0x656E80", VA = "0x180657E80")]
		[IteratorStateMachine(typeof(_003CPulse_003Ed__9))]
		private IEnumerator Pulse(float time)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002B8B")]
		[Cpp2IlInjected.Address(RVA = "0x657EE0", Offset = "0x656EE0", VA = "0x180657EE0")]
		public void ColourUpdated(Color colour)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400245F")]
	private int[] _enableUserInputs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002460")]
	[SerializeField]
	private Transform _buttonHolder;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002461")]
	[SerializeField]
	private GameObject _buttonBase;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002462")]
	[SerializeField]
	private Button _buttonElement;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002463")]
	[SerializeField]
	private TextMeshProUGUI _buttonUI;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4002464")]
	[SerializeField]
	private UnityEvent _startGameOnSpace;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002465")]
	[SerializeField]
	private string _costumeColourUp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002466")]
	[SerializeField]
	private string _costumeColourDown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002467")]
	[SerializeField]
	private DemoSetup _setupManager;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002468")]
	[SerializeField]
	private float _pulseTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002469")]
	[SerializeField]
	private string _pulseKey;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x400246A")]
	private List<ButtonCarrier> _buttons;

	[Cpp2IlInjected.Token(Token = "0x6002B7D")]
	[Cpp2IlInjected.Address(RVA = "0x6560F0", Offset = "0x6550F0", VA = "0x1806560F0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B7E")]
	[Cpp2IlInjected.Address(RVA = "0x6564E0", Offset = "0x6554E0", VA = "0x1806564E0")]
	private void AddPlayer(int playerid)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B7F")]
	[Cpp2IlInjected.Address(RVA = "0x656670", Offset = "0x655670", VA = "0x180656670")]
	private void RemovePlayer(int playerid)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B80")]
	[Cpp2IlInjected.Address(RVA = "0x6567E0", Offset = "0x6557E0", VA = "0x1806567E0")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B81")]
	[Cpp2IlInjected.Address(RVA = "0x656A00", Offset = "0x655A00", VA = "0x180656A00")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B82")]
	[Cpp2IlInjected.Address(RVA = "0x656C30", Offset = "0x655C30", VA = "0x180656C30")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B83")]
	[Cpp2IlInjected.Address(RVA = "0x657730", Offset = "0x656730", VA = "0x180657730")]
	private void UpdateButtons()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B84")]
	[Cpp2IlInjected.Address(RVA = "0x657870", Offset = "0x656870", VA = "0x180657870")]
	private void UpdateButtonColour(LocalPlayerInfomationCache player, int arg2)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002B85")]
	[Cpp2IlInjected.Address(RVA = "0x657B30", Offset = "0x656B30", VA = "0x180657B30")]
	public DemoCostumeApplicator()
	{
	}
}
