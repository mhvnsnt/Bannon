using System.Runtime.CompilerServices;
using Cpp2IlInjected;
using UnityEngine;

namespace Cinemachine;

[Cpp2IlInjected.Token(Token = "0x200035B")]
[ExecuteInEditMode]
[AddComponentMenu(null)]
[SaveDuringPlay]
public class GangBeastsGroupComposer : CinemachineComposer
{
	[Cpp2IlInjected.Token(Token = "0x200035C")]
	public enum FramingMode
	{
		[Cpp2IlInjected.Token(Token = "0x400139E")]
		Horizontal,
		[Cpp2IlInjected.Token(Token = "0x400139F")]
		Vertical,
		[Cpp2IlInjected.Token(Token = "0x40013A0")]
		HorizontalAndVertical
	}

	[Cpp2IlInjected.Token(Token = "0x200035D")]
	public enum AdjustmentMode
	{
		[Cpp2IlInjected.Token(Token = "0x40013A2")]
		ZoomOnly,
		[Cpp2IlInjected.Token(Token = "0x40013A3")]
		DollyOnly,
		[Cpp2IlInjected.Token(Token = "0x40013A4")]
		DollyThenZoom
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0xF8")]
	[Cpp2IlInjected.Token(Token = "0x400138E")]
	[Space]
	[Tooltip("The bounding box of the targets should occupy this amount of the screen space.  1 means fill the whole screen.  0.5 means fill half the screen, etc.")]
	public float m_GroupFramingSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0xFC")]
	[Cpp2IlInjected.Token(Token = "0x400138F")]
	[Tooltip("What screen dimensions to consider when framing.  Can be Horizontal, Vertical, or both")]
	public FramingMode m_FramingMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x100")]
	[Cpp2IlInjected.Token(Token = "0x4001390")]
	[Tooltip("How aggressively the camera tries to frame the group. Small numbers are more responsive, rapidly adjusting the camera to keep the group in the frame.  Larger numbers give a more heavy slowly responding camera.")]
	[Range(0f, 20f)]
	public float m_FrameDamping;

	[Cpp2IlInjected.FieldOffset(Offset = "0x104")]
	[Cpp2IlInjected.Token(Token = "0x4001391")]
	[Tooltip("How to adjust the camera to get the desired framing.  You can zoom, dolly in/out, or do both.")]
	public AdjustmentMode m_AdjustmentMode;

	[Cpp2IlInjected.FieldOffset(Offset = "0x108")]
	[Cpp2IlInjected.Token(Token = "0x4001392")]
	[Tooltip("The maximum distance toward the target that this behaviour is allowed to move the camera.")]
	public float m_MaxDollyIn;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10C")]
	[Cpp2IlInjected.Token(Token = "0x4001393")]
	[Tooltip("The maximum distance away the target that this behaviour is allowed to move the camera.")]
	public float m_MaxDollyOut;

	[Cpp2IlInjected.FieldOffset(Offset = "0x110")]
	[Cpp2IlInjected.Token(Token = "0x4001394")]
	[Tooltip("Set this to limit how close to the target the camera can get.")]
	public float m_MinimumDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x114")]
	[Cpp2IlInjected.Token(Token = "0x4001395")]
	[Tooltip("Set this to limit how far from the target the camera can get.")]
	public float m_MaximumDistance;

	[Cpp2IlInjected.FieldOffset(Offset = "0x118")]
	[Cpp2IlInjected.Token(Token = "0x4001396")]
	[Range(1f, 179f)]
	[Tooltip("If adjusting FOV, will not set the FOV lower than this.")]
	public float m_MinimumFOV;

	[Cpp2IlInjected.FieldOffset(Offset = "0x11C")]
	[Cpp2IlInjected.Token(Token = "0x4001397")]
	[Range(1f, 179f)]
	[Tooltip("If adjusting FOV, will not set the FOV higher than this.")]
	public float m_MaximumFOV;

	[Cpp2IlInjected.FieldOffset(Offset = "0x120")]
	[Cpp2IlInjected.Token(Token = "0x4001398")]
	[Tooltip("If adjusting Orthographic Size, will not set it lower than this.")]
	public float m_MinimumOrthoSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x124")]
	[Cpp2IlInjected.Token(Token = "0x4001399")]
	[Tooltip("If adjusting Orthographic Size, will not set it higher than this.")]
	public float m_MaximumOrthoSize;

	[Cpp2IlInjected.FieldOffset(Offset = "0x128")]
	[Cpp2IlInjected.Token(Token = "0x400139A")]
	private float m_prevTargetHeight;

	[Cpp2IlInjected.Token(Token = "0x17000175")]
	public CinemachineTargetGroup TargetGroup
	{
		[Cpp2IlInjected.Token(Token = "0x60011EB")]
		[Cpp2IlInjected.Address(RVA = "0x471710", Offset = "0x470710", VA = "0x180471710")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000176")]
	public Bounds m_LastBounds
	{
		[Cpp2IlInjected.Token(Token = "0x60011ED")]
		[Cpp2IlInjected.Address(RVA = "0x472600", Offset = "0x471600", VA = "0x180472600")]
		[CompilerGenerated]
		get
		{
			return default(Bounds);
		}
		[Cpp2IlInjected.Token(Token = "0x60011EE")]
		[Cpp2IlInjected.Address(RVA = "0x472620", Offset = "0x471620", VA = "0x180472620")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000177")]
	public Matrix4x4 m_lastBoundsMatrix
	{
		[Cpp2IlInjected.Token(Token = "0x60011EF")]
		[Cpp2IlInjected.Address(RVA = "0x472640", Offset = "0x471640", VA = "0x180472640")]
		[CompilerGenerated]
		get
		{
			return default(Matrix4x4);
		}
		[Cpp2IlInjected.Token(Token = "0x60011F0")]
		[Cpp2IlInjected.Address(RVA = "0x472670", Offset = "0x471670", VA = "0x180472670")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x60011EA")]
	[Cpp2IlInjected.Address(RVA = "0x471640", Offset = "0x470640", VA = "0x180471640")]
	private void OnValidate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011EC")]
	[Cpp2IlInjected.Address(RVA = "0x471820", Offset = "0x470820", VA = "0x180471820", Slot = "8")]
	public override void MutateCameraState(CameraState curState, float deltaTime)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60011F1")]
	[Cpp2IlInjected.Address(RVA = "0x4726A0", Offset = "0x4716A0", VA = "0x1804726A0")]
	private float GetTargetHeight(Bounds b)
	{
		return default(float);
	}

	[Cpp2IlInjected.Token(Token = "0x60011F2")]
	[Cpp2IlInjected.Address(RVA = "0x472940", Offset = "0x471940", VA = "0x180472940")]
	public GangBeastsGroupComposer()
	{
	}
}
