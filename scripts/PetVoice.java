import android.Manifest;
import android.media.*;
import com.getcapacitor.*;
import com.getcapacitor.annotation.*;
import java.io.ByteArrayOutputStream;
@CapacitorPlugin(name="PetVoice", permissions={@Permission(alias="mic", strings={Manifest.permission.RECORD_AUDIO})})
public class PetVoice extends Plugin {
 private volatile boolean running=false, enabled=true;
 private Thread worker;
 @PluginMethod public void start(PluginCall call){
  if(getPermissionState("mic")!=PermissionState.GRANTED){requestPermissionForAlias("mic",call,"permissionResult");return;} launch(call);
 }
 @PermissionCallback private void permissionResult(PluginCall call){if(getPermissionState("mic")==PermissionState.GRANTED)launch(call);else call.reject("Microphone denied");}
 private synchronized void launch(PluginCall call){if(worker!=null&&worker.isAlive()){if(running)call.resolve();else call.reject("Microphone stopping");return;}running=true;worker=new Thread(this::loop,"PetVoice");worker.start();call.resolve();}
 @PluginMethod public void enable(PluginCall call){enabled=call.getBoolean("enabled",true);call.resolve();}
 @PluginMethod public void stop(PluginCall call){running=false;call.resolve();}
 @Override protected void handleOnPause(){running=false;}
 @Override protected void handleOnDestroy(){running=false;}
 private void event(String name){notifyListeners(name,new JSObject());}
 private void loop(){AudioRecord rec=null;AudioTrack track=null;try{
 int rate=16000, min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
 rec=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,6400));
 if(rec.getState()!=AudioRecord.STATE_INITIALIZED)throw new IllegalStateException("AudioRecord init");
 short[] buf=new short[320];ByteArrayOutputStream speech=new ByteArrayOutputStream();int quiet=0,voiced=0;rec.startRecording();
 while(running){int n=rec.read(buf,0,buf.length);if(n<=0)continue;if(!enabled){speech.reset();quiet=voiced=0;continue;}double sum=0;for(int i=0;i<n;i++)sum+=(double)buf[i]*buf[i];boolean loud=Math.sqrt(sum/n)>240;
 if(loud){quiet=0;voiced+=n;}else if(speech.size()>0)quiet+=n;
 if(loud||speech.size()>0)for(int i=0;i<n;i++){speech.write(buf[i]&255);speech.write((buf[i]>>8)&255);}
 if(speech.size()>0&&(quiet>=rate*.55||speech.size()>=rate*2*7)){byte[] pcm=speech.toByteArray();speech.reset();if(voiced>=rate*.12&&enabled&&running){rec.stop();event("speaking");int playRate=24000;track=new AudioTrack(AudioManager.STREAM_MUSIC,playRate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(pcm.length,AudioTrack.getMinBufferSize(playRate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT)),AudioTrack.MODE_STATIC);track.write(pcm,0,pcm.length);track.play();long end=System.currentTimeMillis()+pcm.length*1000L/(2*playRate)+100;while(running&&enabled&&System.currentTimeMillis()<end)Thread.sleep(30);track.release();track=null;event("finished");if(running){Thread.sleep(180);rec.startRecording();}}quiet=voiced=0;}
 }
 }catch(Exception e){JSObject o=new JSObject();o.put("message",e.toString());notifyListeners("voiceError",o);}finally{running=false;if(track!=null)track.release();if(rec!=null){try{rec.stop();}catch(Exception ignored){}rec.release();}event("finished");}}
}
