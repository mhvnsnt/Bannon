using System;
using System.Collections;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.Utilities;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005D9")]
public class GangBeastsInputControls : IInputActionCollection2, IInputActionCollection, IEnumerable<InputAction>, IEnumerable, IDisposable
{
	[Cpp2IlInjected.Token(Token = "0x20005DA")]
	public struct PlayerActions
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E75")]
		private GangBeastsInputControls m_Wrapper;

		[Cpp2IlInjected.Token(Token = "0x17000346")]
		public InputAction Jump
		{
			[Cpp2IlInjected.Token(Token = "0x60022C9")]
			[Cpp2IlInjected.Address(RVA = "0x5B55E0", Offset = "0x5B45E0", VA = "0x1805B55E0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000347")]
		public InputAction Kick
		{
			[Cpp2IlInjected.Token(Token = "0x60022CA")]
			[Cpp2IlInjected.Address(RVA = "0x5B5600", Offset = "0x5B4600", VA = "0x1805B5600")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000348")]
		public InputAction Duck
		{
			[Cpp2IlInjected.Token(Token = "0x60022CB")]
			[Cpp2IlInjected.Address(RVA = "0x5B5620", Offset = "0x5B4620", VA = "0x1805B5620")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000349")]
		public InputAction Lift
		{
			[Cpp2IlInjected.Token(Token = "0x60022CC")]
			[Cpp2IlInjected.Address(RVA = "0x5B5640", Offset = "0x5B4640", VA = "0x1805B5640")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034A")]
		public InputAction GrabLeft
		{
			[Cpp2IlInjected.Token(Token = "0x60022CD")]
			[Cpp2IlInjected.Address(RVA = "0x5B5660", Offset = "0x5B4660", VA = "0x1805B5660")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034B")]
		public InputAction GrabRight
		{
			[Cpp2IlInjected.Token(Token = "0x60022CE")]
			[Cpp2IlInjected.Address(RVA = "0x5B5680", Offset = "0x5B4680", VA = "0x1805B5680")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034C")]
		public InputAction Pause
		{
			[Cpp2IlInjected.Token(Token = "0x60022CF")]
			[Cpp2IlInjected.Address(RVA = "0x5B56A0", Offset = "0x5B46A0", VA = "0x1805B56A0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034D")]
		public InputAction CameraNext
		{
			[Cpp2IlInjected.Token(Token = "0x60022D0")]
			[Cpp2IlInjected.Address(RVA = "0x5B56C0", Offset = "0x5B46C0", VA = "0x1805B56C0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034E")]
		public InputAction CameraPrev
		{
			[Cpp2IlInjected.Token(Token = "0x60022D1")]
			[Cpp2IlInjected.Address(RVA = "0x5B56E0", Offset = "0x5B46E0", VA = "0x1805B56E0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700034F")]
		public InputAction CycleTrackingType
		{
			[Cpp2IlInjected.Token(Token = "0x60022D2")]
			[Cpp2IlInjected.Address(RVA = "0x5B5700", Offset = "0x5B4700", VA = "0x1805B5700")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000350")]
		public InputAction PrevSpectator
		{
			[Cpp2IlInjected.Token(Token = "0x60022D3")]
			[Cpp2IlInjected.Address(RVA = "0x5B5720", Offset = "0x5B4720", VA = "0x1805B5720")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000351")]
		public InputAction NextSpectator
		{
			[Cpp2IlInjected.Token(Token = "0x60022D4")]
			[Cpp2IlInjected.Address(RVA = "0x5B5740", Offset = "0x5B4740", VA = "0x1805B5740")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000352")]
		public InputAction MoveHorizontal
		{
			[Cpp2IlInjected.Token(Token = "0x60022D5")]
			[Cpp2IlInjected.Address(RVA = "0x5B5760", Offset = "0x5B4760", VA = "0x1805B5760")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000353")]
		public InputAction MoveVertical
		{
			[Cpp2IlInjected.Token(Token = "0x60022D6")]
			[Cpp2IlInjected.Address(RVA = "0x5B5780", Offset = "0x5B4780", VA = "0x1805B5780")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000354")]
		public bool enabled
		{
			[Cpp2IlInjected.Token(Token = "0x60022DA")]
			[Cpp2IlInjected.Address(RVA = "0x5B5880", Offset = "0x5B4880", VA = "0x1805B5880")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60022C8")]
		[Cpp2IlInjected.Address(RVA = "0x5B55D0", Offset = "0x5B45D0", VA = "0x1805B55D0")]
		public PlayerActions(GangBeastsInputControls wrapper)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022D7")]
		[Cpp2IlInjected.Address(RVA = "0x5B57A0", Offset = "0x5B47A0", VA = "0x1805B57A0")]
		public InputActionMap Get()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60022D8")]
		[Cpp2IlInjected.Address(RVA = "0x5B57C0", Offset = "0x5B47C0", VA = "0x1805B57C0")]
		public void Enable()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022D9")]
		[Cpp2IlInjected.Address(RVA = "0x5B5840", Offset = "0x5B4840", VA = "0x1805B5840")]
		public void Disable()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022DB")]
		[Cpp2IlInjected.Address(RVA = "0x41CF30", Offset = "0x41BF30", VA = "0x18041CF30")]
		public static implicit operator InputActionMap(PlayerActions set)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x60022DC")]
		[Cpp2IlInjected.Address(RVA = "0x5B58B0", Offset = "0x5B48B0", VA = "0x1805B58B0")]
		public void AddCallbacks(IPlayerActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022DD")]
		[Cpp2IlInjected.Address(RVA = "0x5B6FD0", Offset = "0x5B5FD0", VA = "0x1805B6FD0")]
		private void UnregisterCallbacks(IPlayerActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022DE")]
		[Cpp2IlInjected.Address(RVA = "0x5B9550", Offset = "0x5B8550", VA = "0x1805B9550")]
		public void RemoveCallbacks(IPlayerActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x60022DF")]
		[Cpp2IlInjected.Address(RVA = "0x5B95C0", Offset = "0x5B85C0", VA = "0x1805B95C0")]
		public void SetCallbacks(IPlayerActions instance)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005DB")]
	public struct UIActions
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x4001E76")]
		private GangBeastsInputControls m_Wrapper;

		[Cpp2IlInjected.Token(Token = "0x17000355")]
		public InputAction Navigate
		{
			[Cpp2IlInjected.Token(Token = "0x60022E1")]
			[Cpp2IlInjected.Address(RVA = "0x5B97C0", Offset = "0x5B87C0", VA = "0x1805B97C0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000356")]
		public InputAction Submit
		{
			[Cpp2IlInjected.Token(Token = "0x60022E2")]
			[Cpp2IlInjected.Address(RVA = "0x5B97E0", Offset = "0x5B87E0", VA = "0x1805B97E0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000357")]
		public InputAction Cancel
		{
			[Cpp2IlInjected.Token(Token = "0x60022E3")]
			[Cpp2IlInjected.Address(RVA = "0x5B9800", Offset = "0x5B8800", VA = "0x1805B9800")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000358")]
		public InputAction Point
		{
			[Cpp2IlInjected.Token(Token = "0x60022E4")]
			[Cpp2IlInjected.Address(RVA = "0x5B9820", Offset = "0x5B8820", VA = "0x1805B9820")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000359")]
		public InputAction Click
		{
			[Cpp2IlInjected.Token(Token = "0x60022E5")]
			[Cpp2IlInjected.Address(RVA = "0x5B9840", Offset = "0x5B8840", VA = "0x1805B9840")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035A")]
		public InputAction ScrollWheel
		{
			[Cpp2IlInjected.Token(Token = "0x60022E6")]
			[Cpp2IlInjected.Address(RVA = "0x5B9860", Offset = "0x5B8860", VA = "0x1805B9860")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035B")]
		public InputAction MiddleClick
		{
			[Cpp2IlInjected.Token(Token = "0x60022E7")]
			[Cpp2IlInjected.Address(RVA = "0x5B9880", Offset = "0x5B8880", VA = "0x1805B9880")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035C")]
		public InputAction RightClick
		{
			[Cpp2IlInjected.Token(Token = "0x60022E8")]
			[Cpp2IlInjected.Address(RVA = "0x5B98A0", Offset = "0x5B88A0", VA = "0x1805B98A0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035D")]
		public InputAction TrackedDevicePosition
		{
			[Cpp2IlInjected.Token(Token = "0x60022E9")]
			[Cpp2IlInjected.Address(RVA = "0x5B98C0", Offset = "0x5B88C0", VA = "0x1805B98C0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035E")]
		public InputAction TrackedDeviceOrientation
		{
			[Cpp2IlInjected.Token(Token = "0x60022EA")]
			[Cpp2IlInjected.Address(RVA = "0x5B98E0", Offset = "0x5B88E0", VA = "0x1805B98E0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700035F")]
		public InputAction ColourChangeUp
		{
			[Cpp2IlInjected.Token(Token = "0x60022EB")]
			[Cpp2IlInjected.Address(RVA = "0x5B9900", Offset = "0x5B8900", VA = "0x1805B9900")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000360")]
		public InputAction ColourChangeDown
		{
			[Cpp2IlInjected.Token(Token = "0x60022EC")]
			[Cpp2IlInjected.Address(RVA = "0x5B9920", Offset = "0x5B8920", VA = "0x1805B9920")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000361")]
		public InputAction RotateBeast
		{
			[Cpp2IlInjected.Token(Token = "0x60022ED")]
			[Cpp2IlInjected.Address(RVA = "0x5B9940", Offset = "0x5B8940", VA = "0x1805B9940")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000362")]
		public InputAction Costume_Reset
		{
			[Cpp2IlInjected.Token(Token = "0x60022EE")]
			[Cpp2IlInjected.Address(RVA = "0x5B9960", Offset = "0x5B8960", VA = "0x1805B9960")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000363")]
		public InputAction Costume_Tint
		{
			[Cpp2IlInjected.Token(Token = "0x60022EF")]
			[Cpp2IlInjected.Address(RVA = "0x5B9980", Offset = "0x5B8980", VA = "0x1805B9980")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000364")]
		public InputAction Main_User_Change
		{
			[Cpp2IlInjected.Token(Token = "0x60022F0")]
			[Cpp2IlInjected.Address(RVA = "0x5B99A0", Offset = "0x5B89A0", VA = "0x1805B99A0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000365")]
		public InputAction ShowPlayerNames
		{
			[Cpp2IlInjected.Token(Token = "0x60022F1")]
			[Cpp2IlInjected.Address(RVA = "0x5B99C0", Offset = "0x5B89C0", VA = "0x1805B99C0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000366")]
		public InputAction SystemButton
		{
			[Cpp2IlInjected.Token(Token = "0x60022F2")]
			[Cpp2IlInjected.Address(RVA = "0x5B99E0", Offset = "0x5B89E0", VA = "0x1805B99E0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000367")]
		public InputAction SystemMessengerGamepadA
		{
			[Cpp2IlInjected.Token(Token = "0x60022F3")]
			[Cpp2IlInjected.Address(RVA = "0x5B9A00", Offset = "0x5B8A00", VA = "0x1805B9A00")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000368")]
		public InputAction SystemMessengerGamepadB
		{
			[Cpp2IlInjected.Token(Token = "0x60022F4")]
			[Cpp2IlInjected.Address(RVA = "0x5B9A20", Offset = "0x5B8A20", VA = "0x1805B9A20")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000369")]
		public InputAction SystemMessengerKeyboardA
		{
			[Cpp2IlInjected.Token(Token = "0x60022F5")]
			[Cpp2IlInjected.Address(RVA = "0x5B9A40", Offset = "0x5B8A40", VA = "0x1805B9A40")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036A")]
		public InputAction SystemMessengerKeyboardB
		{
			[Cpp2IlInjected.Token(Token = "0x60022F6")]
			[Cpp2IlInjected.Address(RVA = "0x5B9A60", Offset = "0x5B8A60", VA = "0x1805B9A60")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036B")]
		public InputAction SystemMessengerSwitchA
		{
			[Cpp2IlInjected.Token(Token = "0x60022F7")]
			[Cpp2IlInjected.Address(RVA = "0x5B9A80", Offset = "0x5B8A80", VA = "0x1805B9A80")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036C")]
		public InputAction SystemMessengerSwitchB
		{
			[Cpp2IlInjected.Token(Token = "0x60022F8")]
			[Cpp2IlInjected.Address(RVA = "0x5B9AA0", Offset = "0x5B8AA0", VA = "0x1805B9AA0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036D")]
		public InputAction DebugGUIColor
		{
			[Cpp2IlInjected.Token(Token = "0x60022F9")]
			[Cpp2IlInjected.Address(RVA = "0x5B9AC0", Offset = "0x5B8AC0", VA = "0x1805B9AC0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036E")]
		public InputAction Switch_ChangeControllers
		{
			[Cpp2IlInjected.Token(Token = "0x60022FA")]
			[Cpp2IlInjected.Address(RVA = "0x5B9AE0", Offset = "0x5B8AE0", VA = "0x1805B9AE0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x1700036F")]
		public InputAction Menu_Lobby_Kick
		{
			[Cpp2IlInjected.Token(Token = "0x60022FB")]
			[Cpp2IlInjected.Address(RVA = "0x5B9B00", Offset = "0x5B8B00", VA = "0x1805B9B00")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000370")]
		public InputAction Toggle_Public_Private
		{
			[Cpp2IlInjected.Token(Token = "0x60022FC")]
			[Cpp2IlInjected.Address(RVA = "0x5B9B20", Offset = "0x5B8B20", VA = "0x1805B9B20")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000371")]
		public InputAction Invite_Friend
		{
			[Cpp2IlInjected.Token(Token = "0x60022FD")]
			[Cpp2IlInjected.Address(RVA = "0x5B9B40", Offset = "0x5B8B40", VA = "0x1805B9B40")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000372")]
		public InputAction Platform_ShowInfo
		{
			[Cpp2IlInjected.Token(Token = "0x60022FE")]
			[Cpp2IlInjected.Address(RVA = "0x5B9B60", Offset = "0x5B8B60", VA = "0x1805B9B60")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000373")]
		public InputAction PS4_SafeArea
		{
			[Cpp2IlInjected.Token(Token = "0x60022FF")]
			[Cpp2IlInjected.Address(RVA = "0x5B9B80", Offset = "0x5B8B80", VA = "0x1805B9B80")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000374")]
		public InputAction SwitchCostume_Reset
		{
			[Cpp2IlInjected.Token(Token = "0x6002300")]
			[Cpp2IlInjected.Address(RVA = "0x5B9BA0", Offset = "0x5B8BA0", VA = "0x1805B9BA0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000375")]
		public InputAction SwitchCostume_Tint
		{
			[Cpp2IlInjected.Token(Token = "0x6002301")]
			[Cpp2IlInjected.Address(RVA = "0x5B9BC0", Offset = "0x5B8BC0", VA = "0x1805B9BC0")]
			get
			{
				return null;
			}
		}

		[Cpp2IlInjected.Token(Token = "0x17000376")]
		public bool enabled
		{
			[Cpp2IlInjected.Token(Token = "0x6002305")]
			[Cpp2IlInjected.Address(RVA = "0x5B9CC0", Offset = "0x5B8CC0", VA = "0x1805B9CC0")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x60022E0")]
		[Cpp2IlInjected.Address(RVA = "0x5B55D0", Offset = "0x5B45D0", VA = "0x1805B55D0")]
		public UIActions(GangBeastsInputControls wrapper)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002302")]
		[Cpp2IlInjected.Address(RVA = "0x5B9BE0", Offset = "0x5B8BE0", VA = "0x1805B9BE0")]
		public InputActionMap Get()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002303")]
		[Cpp2IlInjected.Address(RVA = "0x5B9C00", Offset = "0x5B8C00", VA = "0x1805B9C00")]
		public void Enable()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002304")]
		[Cpp2IlInjected.Address(RVA = "0x5B9C80", Offset = "0x5B8C80", VA = "0x1805B9C80")]
		public void Disable()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002306")]
		[Cpp2IlInjected.Address(RVA = "0x5B9CF0", Offset = "0x5B8CF0", VA = "0x1805B9CF0")]
		public static implicit operator InputActionMap(UIActions set)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002307")]
		[Cpp2IlInjected.Address(RVA = "0x5B9D10", Offset = "0x5B8D10", VA = "0x1805B9D10")]
		public void AddCallbacks(IUIActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002308")]
		[Cpp2IlInjected.Address(RVA = "0x5BD0E0", Offset = "0x5BC0E0", VA = "0x1805BD0E0")]
		private void UnregisterCallbacks(IUIActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002309")]
		[Cpp2IlInjected.Address(RVA = "0x5C0CD0", Offset = "0x5BFCD0", VA = "0x1805C0CD0")]
		public void RemoveCallbacks(IUIActions instance)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600230A")]
		[Cpp2IlInjected.Address(RVA = "0x5C0D50", Offset = "0x5BFD50", VA = "0x1805C0D50")]
		public void SetCallbacks(IUIActions instance)
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x20005DC")]
	public interface IPlayerActions
	{
		[Cpp2IlInjected.Token(Token = "0x600230B")]
		[Cpp2IlInjected.Address(Slot = "0")]
		void OnJump(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600230C")]
		[Cpp2IlInjected.Address(Slot = "1")]
		void OnKick(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600230D")]
		[Cpp2IlInjected.Address(Slot = "2")]
		void OnDuck(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600230E")]
		[Cpp2IlInjected.Address(Slot = "3")]
		void OnLift(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600230F")]
		[Cpp2IlInjected.Address(Slot = "4")]
		void OnGrabLeft(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002310")]
		[Cpp2IlInjected.Address(Slot = "5")]
		void OnGrabRight(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002311")]
		[Cpp2IlInjected.Address(Slot = "6")]
		void OnPause(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002312")]
		[Cpp2IlInjected.Address(Slot = "7")]
		void OnCameraNext(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002313")]
		[Cpp2IlInjected.Address(Slot = "8")]
		void OnCameraPrev(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002314")]
		[Cpp2IlInjected.Address(Slot = "9")]
		void OnCycleTrackingType(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002315")]
		[Cpp2IlInjected.Address(Slot = "10")]
		void OnPrevSpectator(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002316")]
		[Cpp2IlInjected.Address(Slot = "11")]
		void OnNextSpectator(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002317")]
		[Cpp2IlInjected.Address(Slot = "12")]
		void OnMoveHorizontal(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002318")]
		[Cpp2IlInjected.Address(Slot = "13")]
		void OnMoveVertical(InputAction.CallbackContext context);
	}

	[Cpp2IlInjected.Token(Token = "0x20005DD")]
	public interface IUIActions
	{
		[Cpp2IlInjected.Token(Token = "0x6002319")]
		[Cpp2IlInjected.Address(Slot = "0")]
		void OnNavigate(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231A")]
		[Cpp2IlInjected.Address(Slot = "1")]
		void OnSubmit(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231B")]
		[Cpp2IlInjected.Address(Slot = "2")]
		void OnCancel(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231C")]
		[Cpp2IlInjected.Address(Slot = "3")]
		void OnPoint(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231D")]
		[Cpp2IlInjected.Address(Slot = "4")]
		void OnClick(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231E")]
		[Cpp2IlInjected.Address(Slot = "5")]
		void OnScrollWheel(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600231F")]
		[Cpp2IlInjected.Address(Slot = "6")]
		void OnMiddleClick(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002320")]
		[Cpp2IlInjected.Address(Slot = "7")]
		void OnRightClick(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002321")]
		[Cpp2IlInjected.Address(Slot = "8")]
		void OnTrackedDevicePosition(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002322")]
		[Cpp2IlInjected.Address(Slot = "9")]
		void OnTrackedDeviceOrientation(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002323")]
		[Cpp2IlInjected.Address(Slot = "10")]
		void OnColourChangeUp(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002324")]
		[Cpp2IlInjected.Address(Slot = "11")]
		void OnColourChangeDown(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002325")]
		[Cpp2IlInjected.Address(Slot = "12")]
		void OnRotateBeast(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002326")]
		[Cpp2IlInjected.Address(Slot = "13")]
		void OnCostume_Reset(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002327")]
		[Cpp2IlInjected.Address(Slot = "14")]
		void OnCostume_Tint(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002328")]
		[Cpp2IlInjected.Address(Slot = "15")]
		void OnMain_User_Change(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002329")]
		[Cpp2IlInjected.Address(Slot = "16")]
		void OnShowPlayerNames(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232A")]
		[Cpp2IlInjected.Address(Slot = "17")]
		void OnSystemButton(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232B")]
		[Cpp2IlInjected.Address(Slot = "18")]
		void OnSystemMessengerGamepadA(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232C")]
		[Cpp2IlInjected.Address(Slot = "19")]
		void OnSystemMessengerGamepadB(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232D")]
		[Cpp2IlInjected.Address(Slot = "20")]
		void OnSystemMessengerKeyboardA(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232E")]
		[Cpp2IlInjected.Address(Slot = "21")]
		void OnSystemMessengerKeyboardB(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x600232F")]
		[Cpp2IlInjected.Address(Slot = "22")]
		void OnSystemMessengerSwitchA(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002330")]
		[Cpp2IlInjected.Address(Slot = "23")]
		void OnSystemMessengerSwitchB(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002331")]
		[Cpp2IlInjected.Address(Slot = "24")]
		void OnDebugGUIColor(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002332")]
		[Cpp2IlInjected.Address(Slot = "25")]
		void OnSwitch_ChangeControllers(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002333")]
		[Cpp2IlInjected.Address(Slot = "26")]
		void OnMenu_Lobby_Kick(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002334")]
		[Cpp2IlInjected.Address(Slot = "27")]
		void OnToggle_Public_Private(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002335")]
		[Cpp2IlInjected.Address(Slot = "28")]
		void OnInvite_Friend(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002336")]
		[Cpp2IlInjected.Address(Slot = "29")]
		void OnPlatform_ShowInfo(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002337")]
		[Cpp2IlInjected.Address(Slot = "30")]
		void OnPS4_SafeArea(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002338")]
		[Cpp2IlInjected.Address(Slot = "31")]
		void OnSwitchCostume_Reset(InputAction.CallbackContext context);

		[Cpp2IlInjected.Token(Token = "0x6002339")]
		[Cpp2IlInjected.Address(Slot = "32")]
		void OnSwitchCostume_Tint(InputAction.CallbackContext context);
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001E3F")]
	private readonly InputActionMap m_Player;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001E40")]
	private List<IPlayerActions> m_PlayerActionsCallbackInterfaces;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001E41")]
	private readonly InputAction m_Player_Jump;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4001E42")]
	private readonly InputAction m_Player_Kick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4001E43")]
	private readonly InputAction m_Player_Duck;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x4001E44")]
	private readonly InputAction m_Player_Lift;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001E45")]
	private readonly InputAction m_Player_GrabLeft;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001E46")]
	private readonly InputAction m_Player_GrabRight;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001E47")]
	private readonly InputAction m_Player_Pause;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001E48")]
	private readonly InputAction m_Player_CameraNext;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4001E49")]
	private readonly InputAction m_Player_CameraPrev;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4001E4A")]
	private readonly InputAction m_Player_CycleTrackingType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4001E4B")]
	private readonly InputAction m_Player_PrevSpectator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4001E4C")]
	private readonly InputAction m_Player_NextSpectator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4001E4D")]
	private readonly InputAction m_Player_MoveHorizontal;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4001E4E")]
	private readonly InputAction m_Player_MoveVertical;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4001E4F")]
	private readonly InputActionMap m_UI;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4001E50")]
	private List<IUIActions> m_UIActionsCallbackInterfaces;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4001E51")]
	private readonly InputAction m_UI_Navigate;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4001E52")]
	private readonly InputAction m_UI_Submit;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x4001E53")]
	private readonly InputAction m_UI_Cancel;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x4001E54")]
	private readonly InputAction m_UI_Point;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC8")]
	[Cpp2IlInjected.Token(Token = "0x4001E55")]
	private readonly InputAction m_UI_Click;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD0")]
	[Cpp2IlInjected.Token(Token = "0x4001E56")]
	private readonly InputAction m_UI_ScrollWheel;

	[Cpp2IlInjected.FieldOffset(Offset = "0xD8")]
	[Cpp2IlInjected.Token(Token = "0x4001E57")]
	private readonly InputAction m_UI_MiddleClick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE0")]
	[Cpp2IlInjected.Token(Token = "0x4001E58")]
	private readonly InputAction m_UI_RightClick;

	[Cpp2IlInjected.FieldOffset(Offset = "0xE8")]
	[Cpp2IlInjected.Token(Token = "0x4001E59")]
	private readonly InputAction m_UI_TrackedDevicePosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF0")]
	[Cpp2IlInjected.Token(Token = "0x4001E5A")]
	private readonly InputAction m_UI_TrackedDeviceOrientation;

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x4001E5B")]
	private readonly InputAction m_UI_ColourChangeUp;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4001E5C")]
	private readonly InputAction m_UI_ColourChangeDown;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4001E5D")]
	private readonly InputAction m_UI_RotateBeast;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4001E5E")]
	private readonly InputAction m_UI_Costume_Reset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4001E5F")]
	private readonly InputAction m_UI_Costume_Tint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4001E60")]
	private readonly InputAction m_UI_Main_User_Change;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x4001E61")]
	private readonly InputAction m_UI_ShowPlayerNames;

	[Cpp2IlInjected.FieldOffset(Offset = "0x130")]
	[Cpp2IlInjected.Token(Token = "0x4001E62")]
	private readonly InputAction m_UI_SystemButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x138")]
	[Cpp2IlInjected.Token(Token = "0x4001E63")]
	private readonly InputAction m_UI_SystemMessengerGamepadA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x140")]
	[Cpp2IlInjected.Token(Token = "0x4001E64")]
	private readonly InputAction m_UI_SystemMessengerGamepadB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x148")]
	[Cpp2IlInjected.Token(Token = "0x4001E65")]
	private readonly InputAction m_UI_SystemMessengerKeyboardA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x150")]
	[Cpp2IlInjected.Token(Token = "0x4001E66")]
	private readonly InputAction m_UI_SystemMessengerKeyboardB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x158")]
	[Cpp2IlInjected.Token(Token = "0x4001E67")]
	private readonly InputAction m_UI_SystemMessengerSwitchA;

	[Cpp2IlInjected.FieldOffset(Offset = "0x160")]
	[Cpp2IlInjected.Token(Token = "0x4001E68")]
	private readonly InputAction m_UI_SystemMessengerSwitchB;

	[Cpp2IlInjected.FieldOffset(Offset = "0x168")]
	[Cpp2IlInjected.Token(Token = "0x4001E69")]
	private readonly InputAction m_UI_DebugGUIColor;

	[Cpp2IlInjected.FieldOffset(Offset = "0x170")]
	[Cpp2IlInjected.Token(Token = "0x4001E6A")]
	private readonly InputAction m_UI_Switch_ChangeControllers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x178")]
	[Cpp2IlInjected.Token(Token = "0x4001E6B")]
	private readonly InputAction m_UI_Menu_Lobby_Kick;

	[Cpp2IlInjected.FieldOffset(Offset = "0x180")]
	[Cpp2IlInjected.Token(Token = "0x4001E6C")]
	private readonly InputAction m_UI_Toggle_Public_Private;

	[Cpp2IlInjected.FieldOffset(Offset = "0x188")]
	[Cpp2IlInjected.Token(Token = "0x4001E6D")]
	private readonly InputAction m_UI_Invite_Friend;

	[Cpp2IlInjected.FieldOffset(Offset = "0x190")]
	[Cpp2IlInjected.Token(Token = "0x4001E6E")]
	private readonly InputAction m_UI_Platform_ShowInfo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x198")]
	[Cpp2IlInjected.Token(Token = "0x4001E6F")]
	private readonly InputAction m_UI_PS4_SafeArea;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A0")]
	[Cpp2IlInjected.Token(Token = "0x4001E70")]
	private readonly InputAction m_UI_SwitchCostume_Reset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1A8")]
	[Cpp2IlInjected.Token(Token = "0x4001E71")]
	private readonly InputAction m_UI_SwitchCostume_Tint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B0")]
	[Cpp2IlInjected.Token(Token = "0x4001E72")]
	private int m_GamepadSchemeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B4")]
	[Cpp2IlInjected.Token(Token = "0x4001E73")]
	private int m_KeyboardSchemeIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1B8")]
	[Cpp2IlInjected.Token(Token = "0x4001E74")]
	private int m_MouseSchemeIndex;

	[Cpp2IlInjected.Token(Token = "0x1700033C")]
	public InputActionAsset asset
	{
		[Cpp2IlInjected.Token(Token = "0x60022B3")]
		[Cpp2IlInjected.Address(RVA = "0x3B51D0", Offset = "0x3B41D0", VA = "0x1803B51D0")]
		[CompilerGenerated]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700033D")]
	public InputBinding? bindingMask
	{
		[Cpp2IlInjected.Token(Token = "0x60022B6")]
		[Cpp2IlInjected.Address(RVA = "0x5B4F70", Offset = "0x5B3F70", VA = "0x1805B4F70", Slot = "7")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60022B7")]
		[Cpp2IlInjected.Address(RVA = "0x5B4FC0", Offset = "0x5B3FC0", VA = "0x1805B4FC0", Slot = "8")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700033E")]
	public ReadOnlyArray<InputDevice>? devices
	{
		[Cpp2IlInjected.Token(Token = "0x60022B8")]
		[Cpp2IlInjected.Address(RVA = "0x5B5020", Offset = "0x5B4020", VA = "0x1805B5020", Slot = "9")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x60022B9")]
		[Cpp2IlInjected.Address(RVA = "0x5B5070", Offset = "0x5B4070", VA = "0x1805B5070", Slot = "10")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700033F")]
	public ReadOnlyArray<InputControlScheme> controlSchemes
	{
		[Cpp2IlInjected.Token(Token = "0x60022BA")]
		[Cpp2IlInjected.Address(RVA = "0x5B50F0", Offset = "0x5B40F0", VA = "0x1805B50F0", Slot = "11")]
		get
		{
			return default(ReadOnlyArray<InputControlScheme>);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000340")]
	public IEnumerable<InputBinding> bindings
	{
		[Cpp2IlInjected.Token(Token = "0x60022C0")]
		[Cpp2IlInjected.Address(RVA = "0x5B5220", Offset = "0x5B4220", VA = "0x1805B5220", Slot = "4")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000341")]
	public PlayerActions Player
	{
		[Cpp2IlInjected.Token(Token = "0x60022C3")]
		[Cpp2IlInjected.Address(RVA = "0x5B52C0", Offset = "0x5B42C0", VA = "0x1805B52C0")]
		get
		{
			return default(PlayerActions);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000342")]
	public UIActions UI
	{
		[Cpp2IlInjected.Token(Token = "0x60022C4")]
		[Cpp2IlInjected.Address(RVA = "0x5B52C0", Offset = "0x5B42C0", VA = "0x1805B52C0")]
		get
		{
			return default(UIActions);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000343")]
	public InputControlScheme GamepadScheme
	{
		[Cpp2IlInjected.Token(Token = "0x60022C5")]
		[Cpp2IlInjected.Address(RVA = "0x5B52D0", Offset = "0x5B42D0", VA = "0x1805B52D0")]
		get
		{
			return default(InputControlScheme);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000344")]
	public InputControlScheme KeyboardScheme
	{
		[Cpp2IlInjected.Token(Token = "0x60022C6")]
		[Cpp2IlInjected.Address(RVA = "0x5B53D0", Offset = "0x5B43D0", VA = "0x1805B53D0")]
		get
		{
			return default(InputControlScheme);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000345")]
	public InputControlScheme MouseScheme
	{
		[Cpp2IlInjected.Token(Token = "0x60022C7")]
		[Cpp2IlInjected.Address(RVA = "0x5B54D0", Offset = "0x5B44D0", VA = "0x1805B54D0")]
		get
		{
			return default(InputControlScheme);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60022B4")]
	[Cpp2IlInjected.Address(RVA = "0x5B4470", Offset = "0x5B3470", VA = "0x1805B4470")]
	public GangBeastsInputControls()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022B5")]
	[Cpp2IlInjected.Address(RVA = "0x5B4F20", Offset = "0x5B3F20", VA = "0x1805B4F20", Slot = "17")]
	public void Dispose()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022BB")]
	[Cpp2IlInjected.Address(RVA = "0x5B5160", Offset = "0x5B4160", VA = "0x1805B5160", Slot = "12")]
	public bool Contains(InputAction action)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x60022BC")]
	[Cpp2IlInjected.Address(RVA = "0x5B5180", Offset = "0x5B4180", VA = "0x1805B5180", Slot = "15")]
	public IEnumerator<InputAction> GetEnumerator()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60022BD")]
	[Cpp2IlInjected.Address(RVA = "0x5B5180", Offset = "0x5B4180", VA = "0x1805B5180", Slot = "16")]
	IEnumerator IEnumerable.GetEnumerator()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60022BE")]
	[Cpp2IlInjected.Address(RVA = "0x5B51E0", Offset = "0x5B41E0", VA = "0x1805B51E0", Slot = "13")]
	public void Enable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022BF")]
	[Cpp2IlInjected.Address(RVA = "0x5B5200", Offset = "0x5B4200", VA = "0x1805B5200", Slot = "14")]
	public void Disable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60022C1")]
	[Cpp2IlInjected.Address(RVA = "0x5B5240", Offset = "0x5B4240", VA = "0x1805B5240", Slot = "5")]
	public InputAction FindAction(string actionNameOrId, bool throwIfNotFound = false)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60022C2")]
	[Cpp2IlInjected.Address(RVA = "0x5B5260", Offset = "0x5B4260", VA = "0x1805B5260", Slot = "6")]
	public int FindBinding(InputBinding bindingMask, [Out] InputAction action)
	{
		return default(int);
	}
}
