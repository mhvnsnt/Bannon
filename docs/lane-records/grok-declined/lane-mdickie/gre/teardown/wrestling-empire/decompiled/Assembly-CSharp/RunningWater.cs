using UnityEngine;

public class RunningWater : MonoBehaviour
{
	private Renderer MFHOEOPEPGD;

	private float PNMHDDAMJAK = 0.1f;

	private void Start()
	{
		MFHOEOPEPGD = GetComponent<Renderer>();
		PNMHDDAMJAK = Random.Range(0.025f, 0.25f) * MBLIOKEDHHB.MCJHGEHEPMD;
	}

	private void Update()
	{
		MFHOEOPEPGD.material.SetTextureOffset("_MainTex", new Vector2(0f, LIPNHOMGGHF.CMOMBJMMOBK * PNMHDDAMJAK));
	}
}
