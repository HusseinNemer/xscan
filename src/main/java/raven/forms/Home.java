package raven.forms;

import uk.co.caprica.vlcj.factory.MediaPlayerFactory;
import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Home extends JPanel {

    private List<ModelLocation> locations;
    private int index = 0;
    private HomeOverlay homeOverlay;

    private MediaPlayerFactory factory;
    private EmbeddedMediaPlayer mediaPlayer;
    public Home() {
        init();
        testData();
    }

    private void init() {
        factory = new MediaPlayerFactory();
//men3aref factory

        mediaPlayer = factory.mediaPlayers().newEmbeddedMediaPlayer();
//men3aref l media player 

        Canvas canvas = new Canvas();
//canvas mnesta3mela 3ashen na3mel display lal video 

        mediaPlayer.videoSurface().set(factory.videoSurfaces().newVideoSurface(canvas));
//embed VLC media player functionality


        mediaPlayer.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter() {
            @Override
            public void timeChanged(MediaPlayer mediaPlayer, long newTime) {
                if (newTime >= mediaPlayer.status().length() - 1000) {
                    mediaPlayer.controls().setPosition(0);
                }
            }
        });
        setLayout(new BorderLayout());//men7ota kramet l 2etejeh n/s/e/w and center
        add(canvas);//mna3mell add lal video 
        
        
        //if (login.geti()==1){stop();} test feshel 7a 5ale la zekret l 3h ldaya3ta 3a hall hal tary2a

    }

    private void testData() {
        locations = new ArrayList<>();
        locations.add(new ModelLocation("Computed Tomography\nScan",
                "A CT scan (Computed Tomography) is a powerful imaging tool that provides detailed cross-sectional images of bones, joints, muscles, and soft tissues, helping accurately diagnose injuries or conditions that affect movement and recovery. In our physiotherapy clinic, we use advanced, high-resolution CT technology with low radiation exposure and fast scan times to ensure precise results and patient safety. These high-quality images allow us to develop targeted, effective treatment plans tailored to each patient’s needs.",
                "video/video 1.mp4"));

        locations.add(new ModelLocation("X-RAY\nImaging",
                "X-ray imaging is a widely used diagnostic tool that provides clear images of bones and certain soft tissues, allowing us to detect fractures, joint misalignments, degenerative changes, and other structural abnormalities. In our physiotherapy clinic, we use modern digital X-ray systems that offer high-resolution images with minimal radiation exposure. These fast and accurate scans support our ability to diagnose musculoskeletal conditions effectively and design customized treatment plans that enhance mobility, reduce pain, and support long-term recovery.",
                "video/video 2.mp4"));

        locations.add(new ModelLocation("Echo/Ultrasound\nScan",
                "An echo scan (ultrasound imaging) is a safe, non-invasive diagnostic tool that uses high-frequency sound waves to create real-time images of muscles, tendons, ligaments, joints, and soft tissues. In our physiotherapy clinic, we utilize advanced musculoskeletal ultrasound technology to accurately assess injuries, monitor healing progress, and guide treatment with precision. With no radiation exposure and immediate results, echo scans allow for dynamic assessments during movement, helping us create personalized rehabilitation plans that promote faster and more effective recovery.",
                "video/video 3.mp4"));
    }

    public void initOverlay(JFrame frame) {
        homeOverlay = new HomeOverlay(frame, locations);
        homeOverlay.getOverlay().setEventHomeOverlay(index1 -> {
            play(index1);
        });
        mediaPlayer.overlay().set(homeOverlay);
        mediaPlayer.overlay().enable(true);
    }

    public void play(int index) {
        this.index = index;
        
        
        
        ModelLocation location = locations.get(index);
        if (mediaPlayer.status().isPlaying()) {
            mediaPlayer.controls().stop();
        }
        
        //menshof 2awel lshy 2eza l status la2elo play fa lezem nwa2fo mnerja3 mna3mlo play
        
        mediaPlayer.media().play(location.getVideoPath());
        mediaPlayer.controls().play();
        homeOverlay.getOverlay().setIndex(index);
    }

    public void stop() {
        mediaPlayer.controls().stop();
        mediaPlayer.release();
        factory.release();
    }
}
