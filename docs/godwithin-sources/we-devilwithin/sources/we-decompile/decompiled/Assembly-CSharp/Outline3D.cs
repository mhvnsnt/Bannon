using System;
using System.Collections.Generic;
using System.Linq;
using UnityEngine;

[DisallowMultipleComponent]
public class Outline3D : MonoBehaviour
{
	public enum IFEPJJKAMOB
	{
		OutlineAll,
		OutlineVisible,
		OutlineHidden,
		OutlineAndSilhouette,
		SilhouetteOnly
	}

	[Serializable]
	private class ListVector3
	{
		public List<Vector3> data;
	}

	private static HashSet<Mesh> PHOHBHONAKN = new HashSet<Mesh>();

	[SerializeField]
	private IFEPJJKAMOB outlineMode = IFEPJJKAMOB.OutlineVisible;

	[SerializeField]
	private Color outlineColor = new Color(0f, 0f, 0f, 0f);

	[Range(0f, 10f)]
	[SerializeField]
	private float outlineWidth = 2f;

	[Tooltip("Precompute enabled: Per-vertex calculations are performed in the editor and serialized with the object. Precompute disabled: Per-vertex calculations are performed at runtime in Awake(). This may cause a pause for large meshes.")]
	[SerializeField]
	[Header("Optional")]
	private bool precomputeOutline;

	[HideInInspector]
	[SerializeField]
	private List<Mesh> bakeKeys = new List<Mesh>();

	[SerializeField]
	[HideInInspector]
	private List<ListVector3> bakeValues = new List<ListVector3>();

	private Renderer[] POHBLPBPHAD;

	private Material MIEDIDLMGFE;

	private Material DHNACKJBDHC;

	private bool KLDFOJMBKPE;

	public IFEPJJKAMOB EOOBNLOOMHO
	{
		get
		{
			return outlineMode;
		}
		set
		{
			outlineMode = value;
			KLDFOJMBKPE = true;
		}
	}

	public Color HDFEJHLCEDM
	{
		get
		{
			//IL_0001: Unknown result type (might be due to invalid IL or missing references)
			return outlineColor;
		}
		set
		{
			//IL_0001: Unknown result type (might be due to invalid IL or missing references)
			//IL_0002: Unknown result type (might be due to invalid IL or missing references)
			outlineColor = value;
			KLDFOJMBKPE = true;
		}
	}

	public float PJJBNIMEMDD
	{
		get
		{
			return outlineWidth;
		}
		set
		{
			outlineWidth = value;
			KLDFOJMBKPE = true;
		}
	}

	private void OnValidate()
	{
		KLDFOJMBKPE = true;
		if ((!precomputeOutline && bakeKeys.Count != 0) || bakeKeys.Count != bakeValues.Count)
		{
			bakeKeys.Clear();
			bakeValues.Clear();
		}
		if (precomputeOutline && bakeKeys.Count == 0)
		{
			IPNIHBPMMLG();
		}
	}

	private void JKKFFIJHFON(Mesh DBGOBBDLPKF, Material[] NIHPABCHEEB)
	{
		if (DBGOBBDLPKF.subMeshCount != 1 && DBGOBBDLPKF.subMeshCount <= NIHPABCHEEB.Length)
		{
			int subMeshCount = DBGOBBDLPKF.subMeshCount;
			DBGOBBDLPKF.subMeshCount = subMeshCount + 1;
			DBGOBBDLPKF.SetTriangles(DBGOBBDLPKF.triangles, DBGOBBDLPKF.subMeshCount - 1);
		}
	}

	private void EBBJAJOBFIJ()
	{
		//IL_000c: Unknown result type (might be due to invalid IL or missing references)
		DHNACKJBDHC.SetColor("_OutlineColor", outlineColor);
		switch (outlineMode)
		{
		case IFEPJJKAMOB.OutlineAll:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineVisible:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineHidden:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 5f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineAndSilhouette:
			MIEDIDLMGFE.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.SilhouetteOnly:
			MIEDIDLMGFE.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_ZTest", 5f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", 0f);
			break;
		}
	}

	private List<Vector3> AJMGAOGBGOC(Mesh DBGOBBDLPKF)
	{
		//IL_0078: Unknown result type (might be due to invalid IL or missing references)
		//IL_007d: Unknown result type (might be due to invalid IL or missing references)
		//IL_0091: Unknown result type (might be due to invalid IL or missing references)
		//IL_009a: Unknown result type (might be due to invalid IL or missing references)
		//IL_009f: Unknown result type (might be due to invalid IL or missing references)
		//IL_00a4: Unknown result type (might be due to invalid IL or missing references)
		//IL_00de: Unknown result type (might be due to invalid IL or missing references)
		IEnumerable<IGrouping<Vector3, KeyValuePair<Vector3, int>>> enumerable = from pair in DBGOBBDLPKF.vertices.Select((Vector3 vertex, int index) => new KeyValuePair<Vector3, int>(vertex, index))
			group pair by pair.Key;
		List<Vector3> list = new List<Vector3>(DBGOBBDLPKF.normals);
		foreach (IGrouping<Vector3, KeyValuePair<Vector3, int>> item in enumerable)
		{
			if (item.Count() == 1)
			{
				continue;
			}
			Vector3 val = Vector3.zero;
			foreach (KeyValuePair<Vector3, int> item2 in item)
			{
				val += list[item2.Value];
			}
			((Vector3)(ref val)).Normalize();
			foreach (KeyValuePair<Vector3, int> item3 in item)
			{
				list[item3.Value] = val;
			}
		}
		return list;
	}

	private void Update()
	{
		if (KLDFOJMBKPE)
		{
			KLDFOJMBKPE = false;
			EBBJAJOBFIJ();
		}
	}

	private void Awake()
	{
		POHBLPBPHAD = ((Component)this).GetComponentsInChildren<Renderer>();
		MIEDIDLMGFE = Object.Instantiate<Material>(Resources.Load<Material>("Materials/OutlineMask"));
		DHNACKJBDHC = Object.Instantiate<Material>(Resources.Load<Material>("Materials/OutlineFill"));
		((Object)MIEDIDLMGFE).name = "OutlineMask (Instance)";
		((Object)DHNACKJBDHC).name = "OutlineFill (Instance)";
		KKEBCOFLILG();
		KLDFOJMBKPE = true;
	}

	private void KKEBCOFLILG()
	{
		MeshFilter[] componentsInChildren = ((Component)this).GetComponentsInChildren<MeshFilter>();
		foreach (MeshFilter val in componentsInChildren)
		{
			if (PHOHBHONAKN.Add(val.sharedMesh))
			{
				int num = bakeKeys.IndexOf(val.sharedMesh);
				List<Vector3> list = ((num >= 0) ? bakeValues[num].data : AJMGAOGBGOC(val.sharedMesh));
				val.sharedMesh.SetUVs(3, list);
				Renderer component = ((Component)val).GetComponent<Renderer>();
				if ((Object)(object)component != (Object)null)
				{
					JKKFFIJHFON(val.sharedMesh, component.sharedMaterials);
				}
			}
		}
		SkinnedMeshRenderer[] componentsInChildren2 = ((Component)this).GetComponentsInChildren<SkinnedMeshRenderer>();
		foreach (SkinnedMeshRenderer val2 in componentsInChildren2)
		{
			if (PHOHBHONAKN.Add(val2.sharedMesh))
			{
				val2.sharedMesh.uv4 = (Vector2[])(object)new Vector2[val2.sharedMesh.vertexCount];
				JKKFFIJHFON(val2.sharedMesh, ((Renderer)val2).sharedMaterials);
			}
		}
	}

	private void OnDestroy()
	{
		Object.Destroy((Object)(object)MIEDIDLMGFE);
		Object.Destroy((Object)(object)DHNACKJBDHC);
	}

	private void OnEnable()
	{
		Renderer[] pOHBLPBPHAD = POHBLPBPHAD;
		foreach (Renderer obj in pOHBLPBPHAD)
		{
			List<Material> list = obj.sharedMaterials.ToList();
			list.Add(MIEDIDLMGFE);
			list.Add(DHNACKJBDHC);
			obj.materials = list.ToArray();
			KKEBCOFLILG();
			KLDFOJMBKPE = true;
		}
	}

	private void OnDisable()
	{
		Renderer[] pOHBLPBPHAD = POHBLPBPHAD;
		foreach (Renderer obj in pOHBLPBPHAD)
		{
			List<Material> list = obj.sharedMaterials.ToList();
			list.Remove(MIEDIDLMGFE);
			list.Remove(DHNACKJBDHC);
			obj.materials = list.ToArray();
		}
	}

	private void IPNIHBPMMLG()
	{
		HashSet<Mesh> hashSet = new HashSet<Mesh>();
		MeshFilter[] componentsInChildren = ((Component)this).GetComponentsInChildren<MeshFilter>();
		foreach (MeshFilter val in componentsInChildren)
		{
			if (hashSet.Add(val.sharedMesh))
			{
				List<Vector3> data = AJMGAOGBGOC(val.sharedMesh);
				bakeKeys.Add(val.sharedMesh);
				bakeValues.Add(new ListVector3
				{
					data = data
				});
			}
		}
	}
}
