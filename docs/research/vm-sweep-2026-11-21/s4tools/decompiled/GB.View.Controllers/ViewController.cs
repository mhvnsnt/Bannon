using System;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Controllers;

[Cpp2IlInjected.Token(Token = "0x2000775")]
public abstract class ViewController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000776")]
	public delegate void NewCameraDelegate(Camera newCamera);

	[Cpp2IlInjected.Token(Token = "0x2000777")]
	public class CameraTrackingOverride
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400261E")]
		public Transform lookAt;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400261F")]
		public float distanceFromObject;

		[Cpp2IlInjected.Token(Token = "0x6002D94")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public CameraTrackingOverride()
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x4002616")]
	public static NewCameraDelegate OnNewActiveCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002617")]
	protected bool _canChangeView;

	[Cpp2IlInjected.Token(Token = "0x4002618")]
	protected static ViewController _Instance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002619")]
	protected Camera _ActiveCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400261A")]
	protected URPSettingsApplicator _URPSettingsApplicator;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400261B")]
	private CameraAnchors _CameraAnchors;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400261C")]
	public bool OverrideStopTracking;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400261D")]
	public CameraTrackingOverride overrideTrackingTarget;

	[Cpp2IlInjected.Token(Token = "0x1700048F")]
	public bool CanChange
	{
		[Cpp2IlInjected.Token(Token = "0x6002D80")]
		[Cpp2IlInjected.Address(RVA = "0x3B5280", Offset = "0x3B4280", VA = "0x1803B5280")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000490")]
	public static ViewController Instance
	{
		[Cpp2IlInjected.Token(Token = "0x6002D81")]
		[Cpp2IlInjected.Address(RVA = "0x67F930", Offset = "0x67E930", VA = "0x18067F930")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000491")]
	public Camera ActiveCamera
	{
		[Cpp2IlInjected.Token(Token = "0x6002D82")]
		[Cpp2IlInjected.Address(RVA = "0x67F970", Offset = "0x67E970", VA = "0x18067F970")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002D83")]
		[Cpp2IlInjected.Address(RVA = "0x67FAB0", Offset = "0x67EAB0", VA = "0x18067FAB0")]
		protected set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000492")]
	public URPSettingsApplicator URPSettingsApplicator
	{
		[Cpp2IlInjected.Token(Token = "0x6002D84")]
		[Cpp2IlInjected.Address(RVA = "0x3D5DE0", Offset = "0x3D4DE0", VA = "0x1803D5DE0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000493")]
	public CameraAnchors Anchors
	{
		[Cpp2IlInjected.Token(Token = "0x6002D86")]
		[Cpp2IlInjected.Address(RVA = "0x67FD00", Offset = "0x67ED00", VA = "0x18067FD00")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002D7F")]
	[Cpp2IlInjected.Address(RVA = "0x67F8E0", Offset = "0x67E8E0", VA = "0x18067F8E0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D85")]
	[Cpp2IlInjected.Address(RVA = "0x67FC80", Offset = "0x67EC80", VA = "0x18067FC80")]
	public ViewController()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D87")]
	[Cpp2IlInjected.Address(RVA = "0x67FE20", Offset = "0x67EE20", VA = "0x18067FE20")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D88")]
	[Cpp2IlInjected.Address(Slot = "4")]
	public abstract Vector3 GetForward();

	[Cpp2IlInjected.Token(Token = "0x6002D89")]
	[Cpp2IlInjected.Address(Slot = "5")]
	public abstract Vector3 GetUIPosition(float forwardOffset = 1.2f);

	[Cpp2IlInjected.Token(Token = "0x6002D8A")]
	[Cpp2IlInjected.Address(Slot = "6")]
	public abstract Quaternion GetUIRotation();

	[Cpp2IlInjected.Token(Token = "0x6002D8B")]
	[Cpp2IlInjected.Address(Slot = "7")]
	protected abstract void AddEffects();

	[Cpp2IlInjected.Token(Token = "0x6002D8C")]
	[Cpp2IlInjected.Address(Slot = "8")]
	protected abstract void AddGraphicalElement();

	[Cpp2IlInjected.Token(Token = "0x6002D8D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	protected virtual void SetGraphicsLimiters()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D8E")]
	[Cpp2IlInjected.Address(RVA = "0x67FEB0", Offset = "0x67EEB0", VA = "0x18067FEB0", Slot = "10")]
	public virtual void DoChange(Action move)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D8F")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "11")]
	public virtual void CompleteChange()
	{
	}
}
