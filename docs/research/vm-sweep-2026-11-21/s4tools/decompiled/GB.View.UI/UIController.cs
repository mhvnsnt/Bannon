using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.View.UI;

[Cpp2IlInjected.Token(Token = "0x2000763")]
public class UIController : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x2000764")]
	private enum PositionType
	{
		[Cpp2IlInjected.Token(Token = "0x40025F2")]
		Free,
		[Cpp2IlInjected.Token(Token = "0x40025F3")]
		Face,
		[Cpp2IlInjected.Token(Token = "0x40025F4")]
		Anchor
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000765")]
	private struct VROverriding
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x0")]
		[Cpp2IlInjected.Token(Token = "0x40025F5")]
		public bool overridding;

		[Cpp2IlInjected.FieldOffset(Offset = "0x4")]
		[Cpp2IlInjected.Token(Token = "0x40025F6")]
		public PositionType posType;

		[Cpp2IlInjected.FieldOffset(Offset = "0x8")]
		[Cpp2IlInjected.Token(Token = "0x40025F7")]
		public float uiForward;

		[Cpp2IlInjected.FieldOffset(Offset = "0xC")]
		[Cpp2IlInjected.Token(Token = "0x40025F8")]
		public Vector3 offsetPosition;

		[Cpp2IlInjected.Token(Token = "0x6002D34")]
		[Cpp2IlInjected.Address(RVA = "0x679FE0", Offset = "0x678FE0", VA = "0x180679FE0")]
		public VROverriding(bool active)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40025ED")]
	public float UIForwardMultiplier;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x40025EE")]
	[SerializeField]
	private PositionType _positionType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40025EF")]
	[SerializeField]
	private Vector3 _offsetPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40025F0")]
	[SerializeField]
	private VROverriding _override;

	[Cpp2IlInjected.Token(Token = "0x6002D2B")]
	[Cpp2IlInjected.Address(RVA = "0x678BB0", Offset = "0x677BB0", VA = "0x180678BB0")]
	protected void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D2C")]
	[Cpp2IlInjected.Address(RVA = "0x678D60", Offset = "0x677D60", VA = "0x180678D60")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D2D")]
	[Cpp2IlInjected.Address(RVA = "0x678E00", Offset = "0x677E00", VA = "0x180678E00")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D2E")]
	[Cpp2IlInjected.Address(RVA = "0x678FB0", Offset = "0x677FB0", VA = "0x180678FB0")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D2F")]
	[Cpp2IlInjected.Address(RVA = "0x679110", Offset = "0x678110", VA = "0x180679110")]
	private void SceneManager_activeSceneChanged(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D30")]
	[Cpp2IlInjected.Address(RVA = "0x679120", Offset = "0x678120", VA = "0x180679120")]
	private void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D31")]
	[Cpp2IlInjected.Address(RVA = "0x679180", Offset = "0x678180", VA = "0x180679180")]
	public void MatchCameraLocation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D32")]
	[Cpp2IlInjected.Address(RVA = "0x679720", Offset = "0x678720", VA = "0x180679720")]
	public void MatchAnchorLocation()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D33")]
	[Cpp2IlInjected.Address(RVA = "0x679E90", Offset = "0x678E90", VA = "0x180679E90")]
	public UIController()
	{
	}
}
