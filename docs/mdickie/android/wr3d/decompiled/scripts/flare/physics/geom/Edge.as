package flare.physics.geom
{
   import flash.geom.Vector3D;
   
   public final class Edge extends Vector3D
   {
      
      public var v0:Vertex;
      
      public var v1:Vertex;
      
      public var next:Edge;
      
      public var valid:Boolean = true;
      
      public var tri:Triangle;
      
      public function Edge(v0:Vertex, v1:Vertex)
      {
         super();
         this.v0 = v0;
         this.v1 = v1;
         this.x = v1.x - v0.x;
         this.y = v1.y - v0.y;
         this.z = v1.z - v0.z;
         this.normalize();
      }
   }
}

