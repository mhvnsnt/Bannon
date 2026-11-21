using System;
using System.Collections;
using System.Collections.Generic;
using System.Diagnostics;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using Femur;
using UnityEngine;
using UnityEngine.EventSystems;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004A2")]
public class CostumeCustomization : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20004A3")]
	public enum CostumeActions
	{
		[Cpp2IlInjected.Token(Token = "0x400184D")]
		Reset,
		[Cpp2IlInjected.Token(Token = "0x400184E")]
		NexTint,
		[Cpp2IlInjected.Token(Token = "0x400184F")]
		PrevTint
	}

	[Cpp2IlInjected.Token(Token = "0x20004A4")]
	public delegate void ItemChanged();

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004A5")]
	public class SlotButton
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001850")]
		public ControllerButtons ControllerButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001851")]
		public SelectedMenuInputEvent Reset;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001852")]
		public SelectedMenuInputEvent NextTint;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001853")]
		public SelectedMenuInputEvent RightButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x4001854")]
		public SelectedMenuInputEvent LeftButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4001855")]
		public CostumeParts PrimaryPart;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4001856")]
		public GameObject BaseHilightGameObject;

		[Cpp2IlInjected.Token(Token = "0x6001A09")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public SlotButton()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004A6")]
	public class Slot
	{
		[Cpp2IlInjected.Token(Token = "0x20004A7")]
		[CompilerGenerated]
		private sealed class _003CHilightSelectedSlotEnumerator_003Ed__26 : IEnumerator<object>, IEnumerator, IDisposable
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x4001862")]
			private int _003C_003E1__state;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x4001863")]
			private object _003C_003E2__current;

			[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
			[Cpp2IlInjected.Token(Token = "0x4001864")]
			public Slot _003C_003E4__this;

			[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
			[Cpp2IlInjected.Token(Token = "0x4001865")]
			public ActorCostume actorCostume;

			[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
			[Cpp2IlInjected.Token(Token = "0x4001866")]
			public float duration;

			[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
			[Cpp2IlInjected.Token(Token = "0x4001867")]
			public Color hilight;

			[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
			[Cpp2IlInjected.Token(Token = "0x4001868")]
			private List<Color> _003Ccolors_003E5__2;

			[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
			[Cpp2IlInjected.Token(Token = "0x4001869")]
			private List<Material> _003Cmaterials_003E5__3;

			[Cpp2IlInjected.Token(Token = "0x17000224")]
			object IEnumerator<object>.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6001A1B")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x17000225")]
			object IEnumerator.Current
			{
				[Cpp2IlInjected.Token(Token = "0x6001A1D")]
				[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
				[DebuggerHidden]
				get
				{
					return null;
				}
			}

			[Cpp2IlInjected.Token(Token = "0x6001A18")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			[DebuggerHidden]
			public _003CHilightSelectedSlotEnumerator_003Ed__26(int _003C_003E1__state)
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6001A19")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
			[DebuggerHidden]
			void IDisposable.Dispose()
			{
			}

			[Cpp2IlInjected.Token(Token = "0x6001A1A")]
			[Cpp2IlInjected.Address(RVA = "0x4E3F70", Offset = "0x4E2F70", VA = "0x1804E3F70", Slot = "6")]
			private bool MoveNext()
			{
				return default(bool);
			}

			[Cpp2IlInjected.Token(Token = "0x6001A1C")]
			[Cpp2IlInjected.Address(RVA = "0x4E46E0", Offset = "0x4E36E0", VA = "0x1804E46E0", Slot = "8")]
			[DebuggerHidden]
			void IEnumerator.Reset()
			{
			}
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001857")]
		public SlotButton SlotButton;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001858")]
		public int SlotIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001859")]
		public RigCombine.CombinedObject DefaulItem;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400185A")]
		public List<CostumeObject> Items;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400185B")]
		public List<int> DeactivatedSlots;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400185C")]
		public List<int> DeactivatedBy;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x400185D")]
		private ushort _userSelectedTint;

		[Cpp2IlInjected.FieldOffset(Offset = "0x44")]
		[Cpp2IlInjected.Token(Token = "0x400185E")]
		private int _currentIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x400185F")]
		private bool _active;

		[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
		[Cpp2IlInjected.Token(Token = "0x4001860")]
		private bool _hilightRunning;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
		[Cpp2IlInjected.Token(Token = "0x4001861")]
		private float timeElapsed;

		[Cpp2IlInjected.Token(Token = "0x17000221")]
		public ushort UserSelectedTint
		{
			[Cpp2IlInjected.Token(Token = "0x6001A0A")]
			[Cpp2IlInjected.Address(RVA = "0x4E3830", Offset = "0x4E2830", VA = "0x1804E3830")]
			get
			{
				return default(ushort);
			}
			[Cpp2IlInjected.Token(Token = "0x6001A0B")]
			[Cpp2IlInjected.Address(RVA = "0x4E3840", Offset = "0x4E2840", VA = "0x1804E3840")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000222")]
		public int CurrentIndex
		{
			[Cpp2IlInjected.Token(Token = "0x6001A0C")]
			[Cpp2IlInjected.Address(RVA = "0x4E3850", Offset = "0x4E2850", VA = "0x1804E3850")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000223")]
		public bool Active
		{
			[Cpp2IlInjected.Token(Token = "0x6001A0D")]
			[Cpp2IlInjected.Address(RVA = "0x4E3860", Offset = "0x4E2860", VA = "0x1804E3860")]
			get
			{
				return default(bool);
			}
			[Cpp2IlInjected.Token(Token = "0x6001A0E")]
			[Cpp2IlInjected.Address(RVA = "0x4E3870", Offset = "0x4E2870", VA = "0x1804E3870")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001A0F")]
		[Cpp2IlInjected.Address(RVA = "0x4E3880", Offset = "0x4E2880", VA = "0x1804E3880")]
		public Slot(SlotButton slotButton)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A10")]
		[Cpp2IlInjected.Address(RVA = "0x4E3970", Offset = "0x4E2970", VA = "0x1804E3970")]
		public CostumeObject GetCurrentCostumeObject()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001A11")]
		[Cpp2IlInjected.Address(RVA = "0x4E39F0", Offset = "0x4E29F0", VA = "0x1804E39F0")]
		public void NextItem()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A12")]
		[Cpp2IlInjected.Address(RVA = "0x4E3A50", Offset = "0x4E2A50", VA = "0x1804E3A50")]
		public void PreviousItem()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A13")]
		[Cpp2IlInjected.Address(RVA = "0x4E3AB0", Offset = "0x4E2AB0", VA = "0x1804E3AB0")]
		public void SetItemIndex(int index)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A14")]
		[Cpp2IlInjected.Address(RVA = "0x4E3AC0", Offset = "0x4E2AC0", VA = "0x1804E3AC0")]
		public void ReactiveSlot(int index)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A15")]
		[Cpp2IlInjected.Address(RVA = "0x4E3B90", Offset = "0x4E2B90", VA = "0x1804E3B90")]
		public void HilightSelectedSlot(MonoBehaviour coroutineRunner, ActorCostume actorCostume, Color hilight, float duration = 1f)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A16")]
		[Cpp2IlInjected.Address(RVA = "0x4E3C40", Offset = "0x4E2C40", VA = "0x1804E3C40")]
		[IteratorStateMachine(typeof(_003CHilightSelectedSlotEnumerator_003Ed__26))]
		private IEnumerator HilightSelectedSlotEnumerator(ActorCostume actorCostume, float duration, Color hilight)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6001A17")]
		[Cpp2IlInjected.Address(RVA = "0x4E3CD0", Offset = "0x4E2CD0", VA = "0x1804E3CD0")]
		private List<Material> GetMaterials(GameObject[] gameObjects)
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20004AA")]
	[CompilerGenerated]
	private sealed class _003CApplyCostumeInternal_003Ed__49 : IEnumerator<object>, IEnumerator, IDisposable
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400186E")]
		private int _003C_003E1__state;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400186F")]
		private object _003C_003E2__current;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4001870")]
		public CostumeCustomization _003C_003E4__this;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4001871")]
		public Action onLoadedAction;

		[Cpp2IlInjected.Token(Token = "0x17000226")]
		object IEnumerator<object>.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A2C")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000227")]
		object IEnumerator.Current
		{
			[Cpp2IlInjected.Token(Token = "0x6001A2E")]
			[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "7")]
			[DebuggerHidden]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6001A29")]
		[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
		[DebuggerHidden]
		public _003CApplyCostumeInternal_003Ed__49(int _003C_003E1__state)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A2A")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "5")]
		[DebuggerHidden]
		void IDisposable.Dispose()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001A2B")]
		[Cpp2IlInjected.Address(RVA = "0x4E4A30", Offset = "0x4E3A30", VA = "0x1804E4A30", Slot = "6")]
		private bool MoveNext()
		{
			return default(bool);
		}

		[Cpp2IlInjected.Token(Token = "0x6001A2D")]
		[Cpp2IlInjected.Address(RVA = "0x4E4E20", Offset = "0x4E3E20", VA = "0x1804E4E20", Slot = "8")]
		[DebuggerHidden]
		void IEnumerator.Reset()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001835")]
	public bool EnableHilight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4001836")]
	public Color HilightColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x4001837")]
	public float HilightTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001838")]
	public bool AllowDisabledCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x31")]
	[Cpp2IlInjected.Token(Token = "0x4001839")]
	public bool AllowLockedCostumes;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400183A")]
	public Actor BaseActorPrefab;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400183B")]
	public Transform ActorSpawnLoation;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400183C")]
	public SlotButton[] SlotButtons;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400183D")]
	[HideInInspector]
	public Actor actorInstance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400183E")]
	public VoiceBubble voiceBubble;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400183F")]
	private ActorCostume _actorCostume;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001840")]
	private int playerColorsIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001841")]
	private RemoveUnseenMesh _removeUnseenMesh;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001842")]
	private SkinnedMeshRenderer actorBody;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001843")]
	public List<Slot> Slots;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001844")]
	private RigCombine _rigCombine;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001845")]
	public Actor.Voice _voice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x94")]
	[Cpp2IlInjected.Token(Token = "0x4001846")]
	[HideInInspector]
	public int Voices;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001847")]
	[HideInInspector]
	public string Name;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001848")]
	private CostumeDatabase m_CostumeDatabase;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400184B")]
	private Coroutine _coroutineApplyCostume;

	[Cpp2IlInjected.Token(Token = "0x1700021F")]
	public CostumeDatabase CostumeDatabase
	{
		[Cpp2IlInjected.Token(Token = "0x60019E3")]
		[Cpp2IlInjected.Address(RVA = "0x4DF1F0", Offset = "0x4DE1F0", VA = "0x1804DF1F0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000220")]
	public Actor.Voice Voice
	{
		[Cpp2IlInjected.Token(Token = "0x60019E4")]
		[Cpp2IlInjected.Address(RVA = "0x4DF200", Offset = "0x4DE200", VA = "0x1804DF200")]
		get
		{
			return default(Actor.Voice);
		}
		[Cpp2IlInjected.Token(Token = "0x60019E5")]
		[Cpp2IlInjected.Address(RVA = "0x4DF210", Offset = "0x4DE210", VA = "0x1804DF210")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000044")]
	public event ItemChanged OnItemChange
	{
		[Cpp2IlInjected.Token(Token = "0x60019E6")]
		[Cpp2IlInjected.Address(RVA = "0x4DF340", Offset = "0x4DE340", VA = "0x1804DF340")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60019E7")]
		[Cpp2IlInjected.Address(RVA = "0x4DF3E0", Offset = "0x4DE3E0", VA = "0x1804DF3E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x14000045")]
	public event ItemChanged OnVoiceChange
	{
		[Cpp2IlInjected.Token(Token = "0x60019E8")]
		[Cpp2IlInjected.Address(RVA = "0x4DF480", Offset = "0x4DE480", VA = "0x1804DF480")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x60019E9")]
		[Cpp2IlInjected.Address(RVA = "0x4DF520", Offset = "0x4DE520", VA = "0x1804DF520")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60019EA")]
	[Cpp2IlInjected.Address(RVA = "0x4DF5C0", Offset = "0x4DE5C0", VA = "0x1804DF5C0")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019EB")]
	[Cpp2IlInjected.Address(RVA = "0x4E1100", Offset = "0x4E0100", VA = "0x1804E1100")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019EC")]
	[Cpp2IlInjected.Address(RVA = "0x4E1160", Offset = "0x4E0160", VA = "0x1804E1160")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019ED")]
	[Cpp2IlInjected.Address(RVA = "0x4E1170", Offset = "0x4E0170", VA = "0x1804E1170")]
	public void ChangeItem(MoveDirection dir, int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019EE")]
	[Cpp2IlInjected.Address(RVA = "0x4E13C0", Offset = "0x4E03C0", VA = "0x1804E13C0")]
	public void Load(CostumeSaveEntry costumeSaveEntry)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019EF")]
	[Cpp2IlInjected.Address(RVA = "0x4E18A0", Offset = "0x4E08A0", VA = "0x1804E18A0")]
	public void Randomize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F0")]
	[Cpp2IlInjected.Address(RVA = "0x4E1AF0", Offset = "0x4E0AF0", VA = "0x1804E1AF0")]
	public void Reset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void Activate(bool active)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void resetActorPosistion()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F3")]
	[Cpp2IlInjected.Address(RVA = "0x4E1CC0", Offset = "0x4E0CC0", VA = "0x1804E1CC0")]
	public void ActOnButtonInput(int index, CostumeActions actionIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F4")]
	[Cpp2IlInjected.Address(RVA = "0x4E1D00", Offset = "0x4E0D00", VA = "0x1804E1D00")]
	public void ChangePlayerColor(bool next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F5")]
	[Cpp2IlInjected.Address(RVA = "0x4E1E20", Offset = "0x4E0E20", VA = "0x1804E1E20")]
	public void SetSlotsOverideColors(int slotindex = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F6")]
	[Cpp2IlInjected.Address(RVA = "0x4E1F80", Offset = "0x4E0F80", VA = "0x1804E1F80")]
	public void ApplyButtonSelected()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F7")]
	[Cpp2IlInjected.Address(RVA = "0x4E20B0", Offset = "0x4E10B0", VA = "0x1804E20B0")]
	public CostumeSaveEntry GetCostumeSaveObject()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60019F8")]
	[Cpp2IlInjected.Address(RVA = "0x4E2370", Offset = "0x4E1370", VA = "0x1804E2370")]
	private void ApplyCostume([Optional] Action onLoadedAction)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019F9")]
	[Cpp2IlInjected.Address(RVA = "0x4E24A0", Offset = "0x4E14A0", VA = "0x1804E24A0")]
	[IteratorStateMachine(typeof(_003CApplyCostumeInternal_003Ed__49))]
	private IEnumerator ApplyCostumeInternal(Action onLoadedAction)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60019FA")]
	[Cpp2IlInjected.Address(RVA = "0x4E2500", Offset = "0x4E1500", VA = "0x1804E2500")]
	private void NextTint(int slotIndex, int change = 1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019FB")]
	[Cpp2IlInjected.Address(RVA = "0x4E2760", Offset = "0x4E1760", VA = "0x1804E2760")]
	private void ResetSlot(int slotIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019FC")]
	[Cpp2IlInjected.Address(RVA = "0x4E28D0", Offset = "0x4E18D0", VA = "0x1804E28D0")]
	private void UpdateTintButton(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019FD")]
	[Cpp2IlInjected.Address(RVA = "0x4E29E0", Offset = "0x4E19E0", VA = "0x1804E29E0")]
	private bool IsTintable(int slotIndex)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60019FE")]
	[Cpp2IlInjected.Address(RVA = "0x4E2C60", Offset = "0x4E1C60", VA = "0x1804E2C60")]
	private void HilightSelectedSlot(int slotindex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60019FF")]
	[Cpp2IlInjected.Address(RVA = "0x4E2D80", Offset = "0x4E1D80", VA = "0x1804E2D80")]
	private void DeActiveConflictingSlots(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A00")]
	[Cpp2IlInjected.Address(RVA = "0x4E3090", Offset = "0x4E2090", VA = "0x1804E3090")]
	private void ReActiveConflictingSlots(int index)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A01")]
	[Cpp2IlInjected.Address(RVA = "0x4E3480", Offset = "0x4E2480", VA = "0x1804E3480")]
	private void ClearActiveDeactiveConflictingSlots()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A02")]
	[Cpp2IlInjected.Address(RVA = "0x4E3620", Offset = "0x4E2620", VA = "0x1804E3620")]
	public CostumeCustomization()
	{
	}
}
