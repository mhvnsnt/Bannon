package flare.flsl
{
   public class FLSLShader extends FLSLScope
   {
      
      public var outputVertex:uint;
      
      public var outputFragment:uint;
      
      public function FLSLShader(name:String = null)
      {
         super(name);
      }
      
      private static function merge(srcScope:FLSLScope, destScope:FLSLScope) : void
      {
         var dest:FLSLScope = null;
         var src:FLSLScope = null;
         var len:int = Math.max(destScope.safeZone,srcScope.sources.length);
         if(!destScope.parent)
         {
            destScope.name = srcScope.name;
            destScope.code = srcScope.code;
         }
         destScope.names.length = len;
         destScope.sources.length = len;
         destScope.globals.length = len;
         destScope.locals.length = len;
         for(var i:int = 0; i < srcScope.sources.length; i++)
         {
            dest = destScope.globals[i] as FLSLScope;
            src = srcScope.globals[i] as FLSLScope;
            if(Boolean(i < destScope.safeZone) && Boolean(dest) && Boolean(src))
            {
               if(dest.name != src.name || dest.varType != src.varType)
               {
                  throw "Scopes are not compatible and can not be merged.";
               }
            }
            if(Boolean(i < destScope.safeZone) && Boolean(dest) && Boolean(src))
            {
               merge(src,dest);
            }
            else if(i >= destScope.safeZone || Boolean(!dest) && Boolean(src))
            {
               destScope.names[i] = srcScope.names[i];
               destScope.sources[i] = srcScope.sources[i];
               destScope.globals[i] = srcScope.globals[i];
               destScope.locals[i] = srcScope.locals[i];
               if(Boolean(src) && i >= destScope.safeZone)
               {
                  src.parent = destScope;
               }
            }
         }
      }
      
      public function get currentPass() : int
      {
         return FLSLEngine.currentPass;
      }
      
      public function getNumPasses(technique:String = null) : int
      {
         return getPasses(technique);
      }
      
      public function init(pass:int) : void
      {
         this.outputVertex = 0;
         this.outputFragment = 0;
         FLSLEngine.currentPass = pass;
      }
      
      public function process(filter:FLSLFilter) : void
      {
         merge(filter,this);
         filter.process(this);
         this.outputVertex = FLSLEngine.outputVertex || this.outputVertex;
         this.outputFragment = FLSLEngine.outputFragment || this.outputFragment;
      }
      
      public function build() : FLSLProgram
      {
         return FLSLEngine.build();
      }
   }
}

