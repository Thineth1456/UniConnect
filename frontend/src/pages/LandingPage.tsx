import { Navbar } from '../components/Navbar'
import { CallToAction } from '../components/landing/CallToAction'
import { FeatureCards } from '../components/landing/FeatureCards'
import { Footer } from '../components/landing/Footer'
import { HeroSection } from '../components/landing/HeroSection'
import { HowItWorks } from '../components/landing/HowItWorks'

export default function LandingPage() {
  return (
    <>
      <Navbar />
      <main>
        <HeroSection />
        <FeatureCards />
        <HowItWorks />
        <CallToAction />
      </main>
      <Footer />
    </>
  )
}
