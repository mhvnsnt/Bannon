using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004D9")]
public class RigCombine
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20004DA")]
	public class CombinedObject
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4001952")]
		public GameObject[] MeshGameObjects;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4001953")]
		public GameObject[] AddedGamobjects;

		[Cpp2IlInjected.Token(Token = "0x6001B69")]
		[Cpp2IlInjected.Address(RVA = "0x4FDEC0", Offset = "0x4FCEC0", VA = "0x1804FDEC0")]
		public CombinedObject(GameObject[] meshGameObjects, GameObject[] addedGamobjects)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6001B6A")]
		[Cpp2IlInjected.Address(RVA = "0x4FDED0", Offset = "0x4FCED0", VA = "0x1804FDED0")]
		public void SetActive(bool active)
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4001946")]
	public string CollapseJointGOName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001947")]
	public bool CombineDuplicates;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001948")]
	private GameObject _parentSkinnedMeshRendererGo;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4001949")]
	private List<GameObject> childRootGamobjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400194A")]
	private GameObject[] _childMeshObjectArray;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400194B")]
	private SkinnedMeshRenderer _parentSkinnedMeshRenderer;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400194C")]
	private bool _reConnectConfigruableJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x41")]
	[Cpp2IlInjected.Token(Token = "0x400194D")]
	private bool _collapseJoins;

	[Cpp2IlInjected.FieldOffset(Offset = "0x42")]
	[Cpp2IlInjected.Token(Token = "0x400194E")]
	private bool _disableBreakableJoints;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400194F")]
	private Transform _collapseTarget;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001950")]
	private List<GameObject> addedGameObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001951")]
	private bool _foundViaName;

	[Cpp2IlInjected.Token(Token = "0x6001B54")]
	[Cpp2IlInjected.Address(RVA = "0x4F8500", Offset = "0x4F7500", VA = "0x1804F8500")]
	public CombinedObject CombineGameObjects(GameObject parentSkinnedMeshRendererGo, GameObject[] childPrefabGameObjects)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B55")]
	[Cpp2IlInjected.Address(RVA = "0x4F8590", Offset = "0x4F7590", VA = "0x1804F8590")]
	public CombinedObject CombineGameObjects(GameObject parentSkinnedMeshRendererGo, GameObject[] childPrefabGameObjects, bool reConnectConfigruableJoints)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B56")]
	[Cpp2IlInjected.Address(RVA = "0x4F85A0", Offset = "0x4F75A0", VA = "0x1804F85A0")]
	public CombinedObject CombineGameObjects(GameObject parentSkinnedMeshRendererGo, GameObject[] childPrefabGameObjects, bool reConnectConfigruableJoints, bool collapseJoins)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B57")]
	[Cpp2IlInjected.Address(RVA = "0x4F85C0", Offset = "0x4F75C0", VA = "0x1804F85C0")]
	public CombinedObject CombineGameObjects(GameObject parentSkinnedMeshRendererGo, GameObject[] childPrefabGameObjects, bool reConnectConfigruableJoints, bool collapseJoins, bool disableBreakableJoints)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B58")]
	[Cpp2IlInjected.Address(RVA = "0x4F85E0", Offset = "0x4F75E0", VA = "0x1804F85E0")]
	public CombinedObject CombineGameObjects(GameObject parentSkinnedMeshRendererGo, GameObject[] childPrefabGameObjects, bool reConnectConfigruableJoints, bool collapseJoins, Transform collapseTarget)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B59")]
	[Cpp2IlInjected.Address(RVA = "0x4F8680", Offset = "0x4F7680", VA = "0x1804F8680")]
	private GameObject[] InstGameOjbects(GameObject[] childPrefabGameObjects)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5A")]
	[Cpp2IlInjected.Address(RVA = "0x4F8AE0", Offset = "0x4F7AE0", VA = "0x1804F8AE0")]
	private GameObject[] Combine()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5B")]
	[Cpp2IlInjected.Address(RVA = "0x4F9BD0", Offset = "0x4F8BD0", VA = "0x1804F9BD0")]
	private GameObject[] AttachBones(SkinnedMeshRenderer smr, Transform parentRoot)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5C")]
	[Cpp2IlInjected.Address(RVA = "0x4FAA80", Offset = "0x4F9A80", VA = "0x1804FAA80")]
	private void TotallyHackyNetworkCapeFix(Transform child)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5D")]
	[Cpp2IlInjected.Address(RVA = "0x4FABA0", Offset = "0x4F9BA0", VA = "0x1804FABA0")]
	private Transform FindTransformInBones(Transform trans, string transformName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5E")]
	[Cpp2IlInjected.Address(RVA = "0x4FAD30", Offset = "0x4F9D30", VA = "0x1804FAD30")]
	private Transform FindTransformViaName(Transform trans, string transformName)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B5F")]
	[Cpp2IlInjected.Address(RVA = "0x4FB0F0", Offset = "0x4FA0F0", VA = "0x1804FB0F0")]
	private Transform ParentRequiredBones(Transform bone)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B60")]
	[Cpp2IlInjected.Address(RVA = "0x4FB6E0", Offset = "0x4FA6E0", VA = "0x1804FB6E0")]
	private void AttachBonelessMeshRenderer(GameObject childMeshRenderersGo, Transform parentRoot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B61")]
	[Cpp2IlInjected.Address(RVA = "0x4FBE00", Offset = "0x4FAE00", VA = "0x1804FBE00")]
	private void ReAttachJoints(Transform[] transforms, Transform parentRoot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B62")]
	[Cpp2IlInjected.Address(RVA = "0x4FC270", Offset = "0x4FB270", VA = "0x1804FC270")]
	private void ReAttachJoints(Transform jointTransform, Transform parentRoot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B63")]
	[Cpp2IlInjected.Address(RVA = "0x4FC6D0", Offset = "0x4FB6D0", VA = "0x1804FC6D0")]
	private void ReAttachJoint(Joint joint, Transform parentRoot)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B64")]
	[Cpp2IlInjected.Address(RVA = "0x4FD0C0", Offset = "0x4FC0C0", VA = "0x1804FD0C0")]
	private void CollapsJoint(Joint joint)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B65")]
	[Cpp2IlInjected.Address(RVA = "0x4FD540", Offset = "0x4FC540", VA = "0x1804FD540")]
	private void CollapsJointsInChildren(Transform joint, Transform target)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001B66")]
	[Cpp2IlInjected.Address(RVA = "0x4FD900", Offset = "0x4FC900", VA = "0x1804FD900")]
	private Transform FindTopLvlRigibody(Transform transform)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B67")]
	[Cpp2IlInjected.Address(RVA = "0x4FDC00", Offset = "0x4FCC00", VA = "0x1804FDC00")]
	private GameObject[] AddedChildern(GameObject child)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001B68")]
	[Cpp2IlInjected.Address(RVA = "0x4FDE00", Offset = "0x4FCE00", VA = "0x1804FDE00")]
	public RigCombine()
	{
	}
}
